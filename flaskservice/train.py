from ultralytics import YOLO
import torch

if __name__ == "__main__":

    print("CUDA Available:", torch.cuda.is_available())

    if torch.cuda.is_available():
        print("GPU:", torch.cuda.get_device_name(0))

    model = YOLO("yolov8n.pt")

    model.train(
        data="archive\LU3M6TGT_yolo_format\data.yaml",
        epochs=50,
        imgsz=640,
        batch=8,  # good for RTX 3050 (4GB VRAM)
        device=0,
        workers=2,
        amp=True  # faster training
    )