"""
MathVerse webcam attention helper (OPTIONAL).

Uses Google MediaPipe Face Landmarker to find 478 points on the face in each webcam frame,
then estimates where the head is pointing:

    LOOKING  - a face is in front of the camera and pointing at the screen
    AWAY     - a face is there but the head is turned away (left/right/up/down)
    NO_FACE  - nobody in front of the camera

The Java game asks  http://localhost:5050/status  a few times per second and counts
"look-aways" (2+ seconds away). The game works normally if this helper is not running.

PRIVACY: each frame is analysed in memory and then thrown away.
Nothing is recorded, saved or sent over the internet.

Run:   .venv\\Scripts\\python tracker.py              (shows a small preview window)
       .venv\\Scripts\\python tracker.py --no-preview (no window)
Press Q in the preview window to stop.
"""

import argparse
import json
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

# How far the head may turn before we call it "AWAY" (as a fraction of the face size)
YAW_LIMIT = 0.16     # left / right
PITCH_LIMIT = 0.13   # up / down
CALIBRATION_FRAMES = 30   # the first frames with a face set the "looking at screen" position

status = {"state": "NO_FACE", "faceDetected": False, "yaw": 0.0, "pitch": 0.0}
status_lock = threading.Lock()   # the web server thread and the camera loop share "status"


class StatusHandler(BaseHTTPRequestHandler):
    """Tiny web server: GET /status returns the latest state as JSON."""

    def do_GET(self):
        if self.path != "/status":
            self.send_response(404)
            self.end_headers()
            return
        with status_lock:
            body = json.dumps(status).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.end_headers()
        self.wfile.write(body)

    def log_message(self, *args):
        pass  # keep the console quiet


def head_direction(landmarks):
    """Returns (yaw, pitch): how far the nose is from the middle of the face, sideways and up/down."""
    nose, top, bottom = landmarks[NOSE_TIP], landmarks[FOREHEAD], landmarks[CHIN]
    left, right = landmarks[LEFT_EDGE], landmarks[RIGHT_EDGE]
    width = abs(right.x - left.x) or 1e-6
    height = abs(bottom.y - top.y) or 1e-6
    yaw = (nose.x - (left.x + right.x) / 2) / width
    pitch = (nose.y - (top.y + bottom.y) / 2) / height
    return yaw, pitch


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
        num_faces=1)
    landmarker = vision.FaceLandmarker.create_from_options(options)

    server = ThreadingHTTPServer(("127.0.0.1", PORT), StatusHandler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    print(f"Webcam tracker running. The game reads http://localhost:{PORT}/status")

    camera = cv2.VideoCapture(args.camera, cv2.CAP_DSHOW if os.name == "nt" else cv2.CAP_ANY)
    if not camera.isOpened():
        print("No webcam found. The game will work without it.")
        with status_lock:
            status["state"] = "NO_CAMERA"
        server.shutdown()
        return

    base_yaw = base_pitch = 0.0
    calibrated = 0
    smooth_yaw = smooth_pitch = 0.0
    start = time.monotonic()

    while True:
        ok, frame = camera.read()
        if not ok:
            time.sleep(0.05)
            continue
        frame = cv2.flip(frame, 1)  # mirror image, like a selfie camera
        rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        image = mp.Image(image_format=mp.ImageFormat.SRGB, data=rgb)
        result = landmarker.detect_for_video(image, int((time.monotonic() - start) * 1000))

        if not result.face_landmarks:
            state = "NO_FACE"
            face = False
        else:
            face = True
            yaw, pitch = head_direction(result.face_landmarks[0])
            # Smooth the numbers a little so the state does not flicker.
            smooth_yaw = 0.6 * smooth_yaw + 0.4 * yaw
            smooth_pitch = 0.6 * smooth_pitch + 0.4 * pitch
            if calibrated < CALIBRATION_FRAMES:
                # Assume the child looks at the screen when the game starts: learn that position.
                base_yaw += (smooth_yaw - base_yaw) / (calibrated + 1)
                base_pitch += (smooth_pitch - base_pitch) / (calibrated + 1)
                calibrated += 1
            turned = (abs(smooth_yaw - base_yaw) > YAW_LIMIT
                      or abs(smooth_pitch - base_pitch) > PITCH_LIMIT)
            state = "AWAY" if turned else "LOOKING"

        with status_lock:
            status["state"] = state
            status["faceDetected"] = face
            status["yaw"] = round(smooth_yaw - base_yaw, 3)
            status["pitch"] = round(smooth_pitch - base_pitch, 3)

        if not args.no_preview:
            colour = {"LOOKING": (60, 180, 60), "AWAY": (0, 140, 255), "NO_FACE": (60, 60, 220)}[state]
            small = cv2.resize(frame, (400, 300))
            cv2.rectangle(small, (0, 0), (400, 36), colour, -1)
            cv2.putText(small, f"{state}   (press Q to stop)", (10, 25),
                        cv2.FONT_HERSHEY_SIMPLEX, 0.65, (255, 255, 255), 2)
            cv2.imshow("MathVerse webcam tracker", small)
            if cv2.waitKey(1) & 0xFF in (ord("q"), ord("Q")):
                break

    camera.release()
    cv2.destroyAllWindows()
    server.shutdown()


if __name__ == "__main__":
    main()
