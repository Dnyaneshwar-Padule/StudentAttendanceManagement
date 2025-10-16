from flask import Flask, request, jsonify, send_file
import cv2
import numpy as np
import os
from io import BytesIO
import threading

app = Flask(__name__)

# Load face cascade
cascade_path = os.path.join(os.path.dirname(__file__), 'data', 'haarcascade_frontalface_default.xml')
if not os.path.exists(cascade_path):
    cascade_path = cv2.data.haarcascades + 'haarcascade_frontalface_default.xml'

face_cascade = cv2.CascadeClassifier(cascade_path)

# Thread-safe result container
class FaceDetectionResult:
    def __init__(self):
        self.result = None

def process_request(file_bytes, output):
    img = cv2.imdecode(file_bytes, cv2.IMREAD_COLOR)
    
    if img is None:
        output.result = {'success': False, 'message': 'Invalid image file'}
        return

    gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
    faces = face_cascade.detectMultiScale(gray, scaleFactor=1.5, minNeighbors=2, minSize=(30, 30))

    if len(faces) == 0:
        output.result = {'success': False, 'message': 'No face detected'}
        return
    if len(faces) > 1:
        output.result = {'success': False, 'message': 'Multiple faces found in image'}
        return

    (x, y, w, h) = faces[0]
    cropped_face = img[y:y+h, x:x+w]

    ret, buffer = cv2.imencode('.jpg', cropped_face)
    if not ret:
        output.result = {'success': False, 'message': 'Failed to encode image'}
        return

    output.result = buffer.tobytes()

@app.route('/detect-face', methods=['POST'])
def detect_face():
    if 'image' not in request.files:
        return jsonify({'success': False, 'message': 'No image provided'}), 400

    file = request.files['image']
    file_bytes = np.frombuffer(file.read(), np.uint8)

    # Create a result holder and thread
    output = FaceDetectionResult()
    thread = threading.Thread(target=process_request, args=(file_bytes, output))
    thread.start()
    thread.join()

    if isinstance(output.result, bytes):
        return send_file(
            BytesIO(output.result),
            mimetype='image/jpeg',
            as_attachment=False,
            download_name='cropped_face.jpg'
        )
    else:
        return jsonify(output.result), 200

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
