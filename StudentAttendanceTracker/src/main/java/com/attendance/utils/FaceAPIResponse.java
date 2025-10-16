package com.attendance.utils;

//FaceAPIResponse.java
public class FaceAPIResponse {
 private byte[] croppedImage;
 private String errorMessage;

 public FaceAPIResponse(byte[] croppedImage, String errorMessage) {
     this.croppedImage = croppedImage;
     this.errorMessage = errorMessage;
 }

 public byte[] getCroppedImage() {
     return croppedImage;
 }

 public String getErrorMessage() {
     return errorMessage;
 }
}
