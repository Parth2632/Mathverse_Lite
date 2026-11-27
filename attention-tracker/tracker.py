"""
MathVerse webcam attention helper (OPTIONAL).

Uses Google MediaPipe Face Landmarker. For every webcam frame it gives:
  * 478 face points (landmarks)  -> head direction, distance from screen, head movement
  * 52 "blendshapes" (0..1)      -> eyes looking left/right/up/down, blinking, jaw open (yawn)

From these we report:
  state      LOOKING | EYES_AWAY | HEAD_TURNED | EYES_CLOSED | NO_FACE
  tooClose   the face is very close to the screen
  counters   blinks, yawns, drowsy events (eyes closed 1.5 s+), movement (for restlessness)

CONSENT: the camera is OFF until the game sends POST /start (only when the parent allowed the
camera AND the child said OK). POST /stop, or no request for 10 seconds, switches it off again.
While it is off the camera light is off and the state is PAUSED.

The Java game asks  http://localhost:5050/status  a few times per second.
The game works normally if this helper is not running.

PRIVACY: each frame is analysed in memory and then thrown away.
Nothing is recorded, saved or sent over the internet.

Run:   .venv\\Scripts\\python tracker.py              (shows a small preview window)
       .venv\\Scripts\\python tracker.py --no-preview (no window)
Press Q in the preview window to stop.
"""

import argparse
import json
import math
import os
import threading
import time
import urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

import cv2
import mediapipe as mp
from mediapipe.tasks.python import BaseOptions, vision

PORT = 5050
MODEL_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)), "models", "face_landmarker.task")
MODEL_URL = ("https://storage.googleapis.com/mediapipe-models/face_landmarker/"
             "face_landmarker/float16/latest/face_landmarker.task")

# Face landmark numbers (from MediaPipe's face mesh map)
NOSE_TIP, FOREHEAD, CHIN, LEFT_EDGE, RIGHT_EDGE = 1, 10, 152, 234, 454

# ----- thresholds (simple, explainable rules) -----
CALIBRATION_FRAMES = 40    # first frames with a face = this child's normal "looking at the screen"
YAW_LIMIT = 0.16           # head turned left/right (fraction of face width)
PITCH_LIMIT = 0.13         # head turned up/down (fraction of face height)
GAZE_SIDE_LIMIT = 0.35     # eyes looking left/right more than normal
GAZE_UP_LIMIT = 0.35       # eyes looking up more than normal
GAZE_DOWN_LIMIT = 0.50     # eyes looking down more than normal (a bit allowed: keyboard)
EYES_CLOSED = 0.45         # eyeBlink blendshape (average of both eyes)
BLINK_MAX_S = 0.4          # closed shorter than this = a blink
DROWSY_S = 1.5             # closed longer than this = one drowsy event
YAWN_JAW = 0.55            # jawOpen blendshape
YAWN_S = 0.8               # mouth wide open this long = one yawn
TOO_CLOSE_WIDTH = 0.50     # face wider than half the camera image = too close
MOVE_SAMPLE_S = 0.5        # head movement is measured every half second

status = {
    "state": "NO_FACE", "faceDetected": False, "tooClose": False,
    "blinks": 0, "yawns": 0, "drowsyEvents": 0,
    "movementSum": 0.0, "movementSamples": 0,
    "yaw": 0.0, "pitch": 0.0, "gaze": "",
}
status_lock = threading.Lock()   # the web server thread and the camera loop share "status"
control = {"active": False, "last_request": 0.0}   # set by POST /start and /stop
AUTO_STOP_S = 10   # no request from the game for this long (e.g. it crashed) -> switch the camera off


class StatusHandler(BaseHTTPRequestHandler):
    """Tiny web server: GET /status returns the latest values as JSON."""

    def do_POST(self):
        """POST /start switches the camera on, POST /stop switches it off."""
        if self.path not in ("/start", "/stop"):
            self.send_response(404)
            self.end_headers()
            return
        with status_lock:
            control["active"] = self.path == "/start"
            control["last_request"] = time.monotonic()
        self.send_response(200)
        self.end_headers()

    def do_GET(self):
        if self.path != "/status":
            self.send_response(404)
            self.end_headers()
            return
        with status_lock:
            control["last_request"] = time.monotonic()
            body = json.dumps(status).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.end_headers()
        self.wfile.write(body)

    def log_message(self, *args):
        pass  # keep the console quiet


def head_direction(landmarks):
    """(yaw, pitch): how far the nose is from the middle of the face, sideways and up/down."""
    nose, top, bottom = landmarks[NOSE_TIP], landmarks[FOREHEAD], landmarks[CHIN]
    left, right = landmarks[LEFT_EDGE], landmarks[RIGHT_EDGE]
    width = abs(right.x - left.x) or 1e-6
    height = abs(bottom.y - top.y) or 1e-6
    yaw = (nose.x - (left.x + right.x) / 2) / width
    pitch = (nose.y - (top.y + bottom.y) / 2) / height
    return yaw, pitch, width


def gaze_values(blendshapes):
    """Turns the blendshape list into a dict and works out sideways/up/down eye gaze."""
    b = {c.category_name: c.score for c in blendshapes}
    side = max(b["eyeLookOutLeft"], b["eyeLookInLeft"], b["eyeLookOutRight"], b["eyeLookInRight"])
    up = (b["eyeLookUpLeft"] + b["eyeLookUpRight"]) / 2
    down = (b["eyeLookDownLeft"] + b["eyeLookDownRight"]) / 2
    closed = (b["eyeBlinkLeft"] + b["eyeBlinkRight"]) / 2
    return side, up, down, closed, b["jawOpen"]


class Baseline:
    """Running average of the first frames: the child's normal head and eye position."""

    def __init__(self):
        self.count = 0
        self.values = {}

    def add(self, name, value):
        old = self.values.get(name, 0.0)
        self.values[name] = old + (value - old) / (self.count + 1)

    def ready(self):
        return self.count >= CALIBRATION_FRAMES


def main():
    parser = argparse.ArgumentParser(description="MathVerse webcam attention helper")
    parser.add_argument("--no-preview", action="store_true", help="do not show the camera window")
    parser.add_argument("--camera", type=int, default=0, help="camera number (default 0)")
    args = parser.parse_args()

    if not os.path.exists(MODEL_PATH):
        print("Downloading the MediaPipe face model (about 4 MB)...")
        os.makedirs(os.path.dirname(MODEL_PATH), exist_ok=True)
        urllib.request.urlretrieve(MODEL_URL, MODEL_PATH)

    options = vision.FaceLandmarkerOptions(
        base_options=BaseOptions(model_asset_path=MODEL_PATH),
        running_mode=vision.RunningMode.VIDEO,
        output_face_blendshapes=True,
        num_faces=1)
    landmarker = vision.FaceLandmarker.create_from_options(options)

    server = ThreadingHTTPServer(("127.0.0.1", PORT), StatusHandler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    print(f"Webcam tracker running. The game reads http://localhost:{PORT}/status")

    print("The camera stays OFF until the game asks for it (parent allowed + child agreed).")
    with status_lock:
        status["state"] = "PAUSED"

    camera = None
    start = time.monotonic()

    while True:
        # ----- consent: only use the camera while the game has switched it on -----
        with status_lock:
            if control["active"] and time.monotonic() - control["last_request"] > AUTO_STOP_S:
                control["active"] = False   # the game stopped asking: switch off for safety
            active = control["active"]
        if not active:
            if camera is not None:
                camera.release()            # the camera light goes off
                camera = None
                cv2.destroyAllWindows()
                print("Camera off.")
            with status_lock:
                status["state"] = "PAUSED"
            time.sleep(0.2)
            continue
        if camera is None:
            camera = cv2.VideoCapture(args.camera, cv2.CAP_DSHOW if os.name == "nt" else cv2.CAP_ANY)
            if not camera.isOpened():
                print("No webcam found. The game will work without it.")
                camera = None
                with status_lock:
                    status["state"] = "NO_CAMERA"
                    control["active"] = False
                continue
            print("Camera on (round started).")
            # every time the camera starts, calibrate again for whoever is sitting there
            base = Baseline()
            smooth = {"yaw": 0.0, "pitch": 0.0, "side": 0.0, "up": 0.0, "down": 0.0}
            closed_since = None        # when the eyes closed
            drowsy_counted = False
            jaw_since = None           # when the mouth opened wide
            yawn_counted = False
            last_sample_time = 0.0
            last_nose = None

        ok, frame = camera.read()
        if not ok:
            time.sleep(0.05)
            continue
        frame = cv2.flip(frame, 1)  # mirror image, like a selfie camera
        now = time.monotonic()
        rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        image = mp.Image(image_format=mp.ImageFormat.SRGB, data=rgb)
        result = landmarker.detect_for_video(image, int((now - start) * 1000))

        updates = {}
        if not result.face_landmarks:
            state, gaze_note = "NO_FACE", ""
            closed_since = jaw_since = None
            updates.update(faceDetected=False, tooClose=False)
        else:
            landmarks = result.face_landmarks[0]
            yaw, pitch, width = head_direction(landmarks)
            side, up, down, closed, jaw = gaze_values(result.face_blendshapes[0])

            # Smooth the numbers a little so the state does not flicker.
            for name, value in (("yaw", yaw), ("pitch", pitch), ("side", side), ("up", up), ("down", down)):
                smooth[name] = 0.6 * smooth[name] + 0.4 * value
            if not base.ready():
                for name in smooth:
                    base.add(name, smooth[name])
                base.add("closed", closed)
                base.count += 1
            b = base.values

            # --- eyes closed: blink, or drowsy if it lasts long ---
            # Looking down also raises the blink score, so we compare with this child's normal value.
            if closed > max(EYES_CLOSED, b.get("closed", 0) + 0.3):
                if closed_since is None:
                    closed_since, drowsy_counted = now, False
                if not drowsy_counted and now - closed_since >= DROWSY_S:
                    updates["drowsyEvents"] = status["drowsyEvents"] + 1
                    drowsy_counted = True
            else:
                if closed_since is not None and now - closed_since <= BLINK_MAX_S:
                    updates["blinks"] = status["blinks"] + 1
                closed_since = None

            # --- yawn: mouth wide open for a while ---
            if jaw > YAWN_JAW:
                if jaw_since is None:
                    jaw_since, yawn_counted = now, False
                if not yawn_counted and now - jaw_since >= YAWN_S:
                    updates["yawns"] = status["yawns"] + 1
                    yawn_counted = True
            else:
                jaw_since = None

            # --- restlessness: how far the nose moved in the last half second ---
            if now - last_sample_time >= MOVE_SAMPLE_S:
                nose = landmarks[NOSE_TIP]
                if last_nose is not None:
                    moved = math.hypot(nose.x - last_nose[0], nose.y - last_nose[1]) / width
                    updates["movementSum"] = round(status["movementSum"] + moved, 4)
                    updates["movementSamples"] = status["movementSamples"] + 1
                last_nose, last_sample_time = (nose.x, nose.y), now

            # --- decide the state (most important first) ---
            gaze_note = ""
            eyes_closed_long = closed_since is not None and now - closed_since > BLINK_MAX_S
            head_turned = (abs(smooth["yaw"] - b.get("yaw", 0)) > YAW_LIMIT
                           or abs(smooth["pitch"] - b.get("pitch", 0)) > PITCH_LIMIT)
            if smooth["side"] - b.get("side", 0) > GAZE_SIDE_LIMIT:
                gaze_note = "sideways"
            elif smooth["up"] - b.get("up", 0) > GAZE_UP_LIMIT:
                gaze_note = "up"
            elif smooth["down"] - b.get("down", 0) > GAZE_DOWN_LIMIT:
                gaze_note = "down"

            if eyes_closed_long:
                state = "EYES_CLOSED"
            elif head_turned:
                state = "HEAD_TURNED"
            elif gaze_note:
                state = "EYES_AWAY"
            else:
                state = "LOOKING"

            updates.update(faceDetected=True, tooClose=width > TOO_CLOSE_WIDTH,
                           yaw=round(smooth["yaw"] - b.get("yaw", 0), 3),
                           pitch=round(smooth["pitch"] - b.get("pitch", 0), 3))

        with status_lock:
            status.update(updates)
            status["state"] = state
            status["gaze"] = gaze_note

        if not args.no_preview:
            show_preview(frame, state)
            if cv2.waitKey(1) & 0xFF in (ord("q"), ord("Q")):
                break

    if camera is not None:
        camera.release()
    cv2.destroyAllWindows()
    server.shutdown()


def show_preview(frame, state):
    """A small window with the camera image and the current values (nothing is saved)."""
    colours = {"LOOKING": (60, 180, 60), "EYES_AWAY": (0, 165, 255), "HEAD_TURNED": (0, 120, 255),
               "EYES_CLOSED": (200, 80, 160), "NO_FACE": (60, 60, 220)}
    with status_lock:
        s = dict(status)
    restless = 0
    if s["movementSamples"]:
        restless = min(100, round(s["movementSum"] / s["movementSamples"] * 250))
    small = cv2.resize(frame, (420, 315))
    cv2.rectangle(small, (0, 0), (420, 36), colours.get(state, (90, 90, 90)), -1)
    cv2.putText(small, state + ("  TOO CLOSE" if s["tooClose"] else ""), (10, 25),
                cv2.FONT_HERSHEY_SIMPLEX, 0.7, (255, 255, 255), 2)
    info = f"blinks {s['blinks']}  yawns {s['yawns']}  drowsy {s['drowsyEvents']}  restless {restless}"
    cv2.rectangle(small, (0, 285), (420, 315), (30, 30, 30), -1)
    cv2.putText(small, info, (8, 305), cv2.FONT_HERSHEY_SIMPLEX, 0.45, (255, 255, 255), 1)
    cv2.imshow("MathVerse webcam tracker (Q to stop)", small)


if __name__ == "__main__":
    main()
