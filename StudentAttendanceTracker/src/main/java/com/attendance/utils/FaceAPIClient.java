package com.attendance.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

public class FaceAPIClient {

    /**
     * Sends the image file to the Python face detection API and returns the cropped face as a byte array.
     * 
     * @param imageFile The image file to send.
     * @return The cropped face image as byte[] if successful, or null on error.
     * @throws IOException if an I/O error occurs.
     */

	 public static FaceAPIResponse sendToFaceAPI(File imageFile) throws IOException {
	        String apiUrl = "http://localhost:5000/detect-face";
	        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
	            HttpPost httpPost = new HttpPost(apiUrl);

	            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
	            builder.addBinaryBody("image", imageFile, ContentType.create("image/jpeg"), imageFile.getName());
	            HttpEntity multipart = builder.build();
	            httpPost.setEntity(multipart);

	            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
	                int statusCode = response.getStatusLine().getStatusCode();
	                HttpEntity entity = response.getEntity();
	                
	                if (statusCode == 200 && entity != null) {
	                    String contentType = entity.getContentType().getValue();

	                    if (contentType.contains("application/json")) {
	                        String json = EntityUtils.toString(entity);
	                        String errorMessage = extractErrorMessage(json);
	                        return new FaceAPIResponse(null, errorMessage);
	                    } else if (contentType.contains("image/jpeg")) {
	                        byte[] imageBytes = EntityUtils.toByteArray(entity);
	                        return new FaceAPIResponse(imageBytes, null);
	                    } else {
	                    	return new FaceAPIResponse(null, "Encountered problem while processig image, unexpected content type: " + contentType);	                    	
	                        //return new FaceAPIResponse(null, "Unexpected content type: " + contentType);
	                    }
	                } else {
	                    return new FaceAPIResponse(null, "Unable to process image, please try again !");
	                   // return new FaceAPIResponse(null, "Face API returned error status: " + statusCode);
	                }
	            }
	        }
	    }

	    private static String extractErrorMessage(String json) {
	        // Simple JSON parsing (you can use org.json or Jackson if available)
	        int messageIndex = json.indexOf("\"message\"");
	        if (messageIndex != -1) {
	            int colonIndex = json.indexOf(":", messageIndex);
	            int startQuote = json.indexOf("\"", colonIndex + 1);
	            int endQuote = json.indexOf("\"", startQuote + 1);
	            if (startQuote != -1 && endQuote != -1) {
	                return json.substring(startQuote + 1, endQuote);
	            }
	        }
	        return "Unknown error from Face API";
	    }

    /**
     * Saves the given byte array as a JPEG image to the specified path.
     * 
     * @param imageBytes The image data to save.
     * @param outputFile The file to which the image is saved.
     * @throws IOException if an I/O error occurs.
     */
    public static void saveImage(byte[] imageBytes, File outputFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(imageBytes);
        }
        System.out.println("Saved cropped face image to: " + outputFile.getAbsolutePath());
    }
    
    /*
    // Example usage within your RegisterServlet:
    public static void main(String[] args) {
        try {
            // Simulate the temporary file you received from the user
            File tempImageFile = new File("src/main/data/tempUploads/sample_face.jpg");
            
            // Send the image to the Python API for face detection/cropping
            byte[] croppedFaceBytes = sendToFaceAPI(tempImageFile);
            
            if (croppedFaceBytes != null) {
                // For example, assume you have a studentId from your DB after registration
                String studentId = "12345";
                // Define the destination path for the cropped image
                File destinationDir = new File("src/main/data/StudentFaces");
                if (!destinationDir.exists()) {
                    destinationDir.mkdirs();
                }
                File finalImageFile = new File(destinationDir, studentId + ".jpg");
                
                // Save the cropped face image
                saveImage(croppedFaceBytes, finalImageFile);
            } else {
                System.err.println("Failed to receive a valid cropped face image from the API.");
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    } */
}

