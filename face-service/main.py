import cv2
import numpy as np
from fastapi import FastAPI, File, HTTPException

app = FastAPI(title="FaceVault face service")

from insightface.app import FaceAnalysis

model =FaceAnalysis(name="buffalo_l", allowed_modules=["detection","recognition"])
model.prepare(ctx_id=-1, det_thresh=0.5)

@app.post("/image-info")
def image_info(file:bytes = File()):
    data = np.frombuffer(file, dtype=np.uint8)
    image = cv2.imdecode(data, cv2.IMREAD_COLOR) if data.size else None
    if image is None:
        raise HTTPException(status_code=400, detail="Not a readable image")

    height, width, channels = image.shape
    return{
        "width":width,
        "height":height,
        "channels":channels,
        "first_pixel_bgr":image[0, 0].tolist(),
        }
@app.post("/faces")
def detect_faces(file: bytes = File()):
    data = np.frombuffer(file, dtype=np.uint8)
    image = cv2.imdecode(data, cv2.IMREAD_COLOR) if data.size else None
    if image is None:
        raise HTTPException(status_code=400, detail="Not a readable image")
    faces = model.get(image)
    return{
        "count": len(faces),
        "faces":[{
            "box": face.bbox.round().astype(int).tolist(),
            "score": round(float(face.det_score), 3),
            "embedding":face.normed_embedding.tolist()}
        for face in faces],
        }

def read_image(file: bytes):
    data = np.frombuffer(file, dtype=np.uint8)
    image = cv2.imdecode(data, cv2.IMREAD_COLOR) if data.size else None
    if image is None:
        raise HTTPException(status_code=400, detail="Not a readable image")
    return image

def face_area(face):
    x1, y1, x2, y2 =face.bbox
    return(x2 - x1)*(y2 - y1)

def main_face(file:bytes):
    faces = model.get(read_image(file))
    if not faces:
        raise HTTPException(status_code=422, detail="No face found")
    return max(faces, key=face_area)

@app.post("/compare")
def compare(file1:bytes = File(), file2:bytes = File()):
    a = main_face(file1).normed_embedding
    b = main_face(file2).normed_embedding
    return{
        "similarity": round(float(np.dot(a, b)), 3),
        "embedding_size":len(a),
        "first_5_numbers": [round(float(n),3) for n in a [:5]],
        }