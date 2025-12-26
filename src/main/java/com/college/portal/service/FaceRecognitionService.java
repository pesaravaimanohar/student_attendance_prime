package com.college.portal.service;

import com.college.portal.service.exception.FaceRecognitionException;

/**
 * Abstract service for face recognition operations
 * This is an abstraction layer - actual implementation can use:
 * - FaceNet, ArcFace, or other deep learning models
 * - Cloud APIs (AWS Rekognition, Azure Face API, etc.)
 * - Local ML libraries (OpenCV, dlib, etc.)
 * 
 * For this implementation, we provide a mock/placeholder that can be
 * replaced with actual face recognition library integration.
 */
public interface FaceRecognitionService {
    
    /**
     * Extract face embedding from image
     * 
     * @param imageBytes Raw image bytes (JPEG/PNG)
     * @return Face embedding as JSON string (array of floats)
     * @throws FaceRecognitionException if no face detected or extraction fails
     */
    String extractFaceEmbedding(byte[] imageBytes) throws FaceRecognitionException;
    
    /**
     * Calculate cosine similarity between two face embeddings
     * 
     * @param embedding1 First embedding (JSON string)
     * @param embedding2 Second embedding (JSON string)
     * @return Similarity score between 0.0 and 1.0 (1.0 = identical)
     */
    double calculateSimilarity(String embedding1, String embedding2);
    
    /**
     * Verify if face matches registered embedding
     * 
     * @param capturedEmbedding Embedding from captured image
     * @param registeredEmbedding Registered embedding from database
     * @param threshold Minimum similarity threshold (default: 0.75)
     * @return true if similarity >= threshold
     */
    boolean verifyFace(String capturedEmbedding, String registeredEmbedding, double threshold);
}

