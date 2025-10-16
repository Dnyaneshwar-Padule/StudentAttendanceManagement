import tkinter as tk
from tkinter import ttk
from datetime import datetime
import cv2
from PIL import Image, ImageTk
import threading
import requests
import time
import os
import face_recognition
import numpy as np
import winsound

# --- Configuration ---
JAVA_API_URL = "http://localhost:8080/StudentAttendanceTracker/face-detect"
ENTRY_MODE = "Entry"
EXIT_MODE = "Exit"
KNOWN_FACES_DIR = r"C:\Diploma-Final-Year-Project\StudentAttendanceTracker\src\main\webapp\data\studentFaces"

# --- Load known faces function ---
def load_known_faces():
    encodings = []
    ids = []
    for filename in os.listdir(KNOWN_FACES_DIR):
        if filename.endswith(".jpg") or filename.endswith(".png"):
            student_id = os.path.splitext(filename)[0]
            path = os.path.join(KNOWN_FACES_DIR, filename)
            image = face_recognition.load_image_file(path)
            face_encs = face_recognition.face_encodings(image)
            if face_encs:
                encodings.append(face_encs[0])
                ids.append(student_id)
            else:
                print(f"[WARNING] No face found in {filename}")
    return encodings, ids

# Load initially
known_face_encodings, known_face_ids = load_known_faces()

# --- Main App ---
class FaceAttendanceApp:
    def __init__(self, root):
        self.root = root
        self.root.title("Face Attendance Tracker")
        self.root.geometry("1000x650")  # Increased height a bit

        self.mode = tk.StringVar(value=ENTRY_MODE)
        self.last_sent_time = 0
        self.cooldown = 5  # seconds
        self.running = True

        # student_id: (timestamp, name, box, color, last_verified_mode)
        self.verified_students = {}
        self.draw_queue = []

        self.current_displayed_id = None  # Track current displayed student
        self.create_widgets()

        self.cap = cv2.VideoCapture(0)
        self.update_video()

    def create_widgets(self):
        self.video_label = tk.Label(self.root)
        self.video_label.pack(side=tk.LEFT, padx=10, pady=10)

        panel = tk.Frame(self.root)
        panel.pack(side=tk.RIGHT, fill=tk.BOTH, expand=True, padx=10, pady=10)

        mode_label = tk.Label(panel, text="Select Mode:", font=("Arial", 12))
        mode_label.pack(pady=(0, 5))

        entry_btn = ttk.Radiobutton(panel, text="Entry", variable=self.mode, value=ENTRY_MODE)
        exit_btn = ttk.Radiobutton(panel, text="Exit", variable=self.mode, value=EXIT_MODE)
        entry_btn.pack(anchor="w")
        exit_btn.pack(anchor="w")

        reload_btn = ttk.Button(panel, text="🔄 Reload Faces", command=self.reload_faces)
        reload_btn.pack(pady=(10, 5))

        self.status_text = tk.Text(panel, height=15, font=("Arial", 10))
        self.status_text.pack(pady=10)
        self.status_text.insert(tk.END, "[INFO] System initialized...\n")
        self.status_text.configure(state='disabled')

        # --- New: student face image below text area ---
        self.student_image_label = tk.Label(panel, text="No face detected", font=("Arial", 10))
        self.student_image_label.pack(pady=(5, 5))

    def reload_faces(self):
        global known_face_encodings, known_face_ids
        known_face_encodings, known_face_ids = load_known_faces()
        self.log_status("[INFO] Known faces reloaded.")
        winsound.Beep(1000, 200)

    def update_video(self):
        ret, frame = self.cap.read()
        if ret:
            frame = cv2.flip(frame, 1)
            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)

            face_locations = face_recognition.face_locations(rgb)
            face_encodings = face_recognition.face_encodings(rgb, face_locations)

            current_time = time.time()
            self.draw_queue = []
            matched_id = None

            for (top, right, bottom, left), face_encoding in zip(face_locations, face_encodings):
                matches = face_recognition.compare_faces(known_face_encodings, face_encoding, tolerance=0.5)
                face_distances = face_recognition.face_distance(known_face_encodings, face_encoding)
                best_match_index = np.argmin(face_distances)

                if matches and matches[best_match_index]:
                    student_id = known_face_ids[best_match_index]
                    matched_id = student_id
                    current_mode = self.mode.get()
                    box_coords = (left, top, right, bottom)

                    student_data = self.verified_students.get(student_id)

                    if student_data:
                        last_mode = student_data[4]
                        if last_mode == current_mode:
                            name, box, color = student_data[1:4]
                            self.draw_queue.append((student_id, name, box, color))
                            continue
                        else:
                            if current_time - self.last_sent_time > self.cooldown:
                                self.last_sent_time = current_time
                                timestamp = datetime.now().isoformat()
                                payload = {
                                    "studentId": student_id,
                                    "mode": current_mode,
                                    "capturedTimestamp": timestamp
                                }
                                threading.Thread(
                                    target=self.send_to_server,
                                    args=(student_id, payload, box_coords, current_mode)
                                ).start()
                            name, box, color = student_data[1:4]
                            self.draw_queue.append((student_id, name, box, color))
                            continue

                    self.draw_queue.append((student_id, "Detecting...", box_coords, (255, 255, 0)))

                    if current_time - self.last_sent_time > self.cooldown:
                        self.last_sent_time = current_time
                        timestamp = datetime.now().isoformat()
                        payload = {
                            "studentId": student_id,
                            "mode": current_mode,
                            "capturedTimestamp": timestamp
                        }
                        threading.Thread(
                            target=self.send_to_server,
                            args=(student_id, payload, box_coords, current_mode)
                        ).start()

            for student_id, name, (left, top, right, bottom), color in self.draw_queue:
                cv2.rectangle(rgb, (left, top), (right, bottom), color, 2)
                cv2.putText(rgb, name, (left, top - 10), cv2.FONT_HERSHEY_SIMPLEX, 0.9, color, 2)

            # Display detected student face image (once per frame)
            if matched_id and matched_id != self.current_displayed_id:
                self.show_student_image(matched_id)
                self.current_displayed_id = matched_id
            elif not matched_id:
                self.student_image_label.config(image='', text="No face detected")
                self.current_displayed_id = None

            img = Image.fromarray(rgb)
            imgtk = ImageTk.PhotoImage(image=img)
            self.video_label.imgtk = imgtk
            self.video_label.configure(image=imgtk)

        if self.running:
            self.root.after(10, self.update_video)

    def show_student_image(self, student_id):
        image_path = os.path.join(KNOWN_FACES_DIR, f"{student_id}.jpg")
        if not os.path.exists(image_path):
            image_path = os.path.join(KNOWN_FACES_DIR, f"{student_id}.png")
            if not os.path.exists(image_path):
                self.student_image_label.config(image='', text="Image not found")
                return

        img = Image.open(image_path).resize((120, 120))
        photo = ImageTk.PhotoImage(img)
        self.student_image_label.config(image=photo, text='')
        self.student_image_label.image = photo  # Keep reference

    def send_to_server(self, student_id, payload, box_coords, current_mode):
        try:
            response = requests.post(JAVA_API_URL, json=payload, timeout=5)
            if response.status_code == 200:
                result = response.json()
                if result.get("status") == "success":
                    name = result.get("studentName", student_id)
                    message = result.get("message")
                    self.log_status(f"✅ {message}")
                    self.verified_students[student_id] = (time.time(), name, box_coords, (0, 255, 0), current_mode)
                elif result.get("status") == "warning":
                    name = result.get("studentName", student_id)
                    message = result.get("message")
                    self.log_status("⚠️ Warning !")
                    self.log_status(f"⚠️ {message}")
                    self.verified_students[student_id] = (time.time(), name, box_coords, (0, 255, 0), current_mode)
                else:
                    self.log_status("❌ Server responded with failure")
                    self.verified_students[student_id] = (time.time(), "Error", box_coords, (0, 0, 255), current_mode)
            else:
                self.log_status(f"❌ Server error: {response.status_code}")
                self.verified_students[student_id] = (time.time(), "Error", box_coords, (0, 0, 255), current_mode)
        except Exception as e:
            self.log_status(f"❌ Exception: {e}")
            self.verified_students[student_id] = (time.time(), "Exception", box_coords, (0, 0, 255), current_mode)

    def log_status(self, message):
        self.status_text.configure(state='normal')
        self.status_text.insert(tk.END, f"{datetime.now().strftime('%H:%M:%S')} - {message}\n")
        self.status_text.configure(state='disabled')
        self.status_text.see(tk.END)

    def shutdown(self):
        self.running = False
        self.cap.release()
        self.root.quit()


# --- Run App ---
if __name__ == "__main__":
    root = tk.Tk()
    app = FaceAttendanceApp(root)

    def on_closing():
        app.shutdown()

    root.protocol("WM_DELETE_WINDOW", on_closing)
    root.mainloop()
