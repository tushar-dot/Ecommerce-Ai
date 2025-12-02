package com.telusko.SpringEcom.service;

// ❗ Change ImageClient to ImageModel
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
// Try the common path for options
import org.springframework.ai.stabilityai.api.StabilityAiImageOptions;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
public class AiImageGeneratorService {

    // ❗ Inject ImageModel instead of ImageClient
    private final ImageModel imageModel;

    public AiImageGeneratorService(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    public byte[] generateImage(String prompt) {
        // Keep your original, shorter method names
        var options = StabilityAiImageOptions.builder()
                .model("stable-diffusion-v3")
                .N(1)
                .responseFormat("png")
                .build();

        ImagePrompt imagePrompt = new ImagePrompt(
                "Generate a high-quality product image of: " + prompt,
                options
        );

        // ❗ Call the ImageModel
        ImageResponse response = imageModel.call(imagePrompt);

        String base64Image = response.getResult().getOutput().getB64Json();

        return Base64.getDecoder().decode(base64Image);
    }
}