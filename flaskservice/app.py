

from flask import Flask, request, jsonify
from ultralytics import YOLO
import cv2
import numpy as np
import base64

app = Flask(__name__)


model = YOLO("runs/detect/train4/weights/best.pt")


@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ok"})


@app.route("/predict", methods=["POST"])
def predict():
    conf       = float(request.form.get("conf", 0.90))
    iou        = float(request.form.get("iou",  0.45))
    image_file = request.files.get("image")

    if not image_file:
        return jsonify({"error": "No image provided"}), 400

    # Read image
    img_bytes = image_file.read()
    img_array = np.frombuffer(img_bytes, np.uint8)
    img       = cv2.imdecode(img_array, cv2.IMREAD_COLOR)

    # Run YOLOv8 — same as your Streamlit code
    results = model.predict(
        img,
        conf=conf,
        iou=iou,
        max_det=100,
        verbose=False
    )

    boxes  = results[0].boxes
    scores = [round(float(b.conf), 3) for b in boxes]

    crater_count = len(scores)
    avg_conf     = round(sum(scores) / len(scores), 3) if scores else 0.0
    peak_conf    = round(max(scores), 3)               if scores else 0.0

    # Annotated image → base64
    annotated        = results[0].plot()
    _, buffer        = cv2.imencode(".jpg", annotated)
    annotated_b64    = base64.b64encode(buffer).decode("utf-8")

    return jsonify({
        "craterCount":    crater_count,
        "avgConfidence":  avg_conf,
        "peakConfidence": peak_conf,
        "scores":         scores,
        "annotatedImage": f"data:image/jpeg;base64,{annotated_b64}"
    })


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)