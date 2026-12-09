package com.parkease.parkinglot_service.service.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class ImageKitStorageService {
    @Value("${app.imagekit.private-key:}")
    private String privateKey;

    @Value("${app.imagekit.upload-url:https://upload.imagekit.io/api/v1/files/upload}")
    private String uploadUrl;

    @Value("${app.imagekit.folder:/parkease/lots}")
    private String folder;

    private final RestTemplate restTemplate = new RestTemplate();

    public boolean isConfigured(){
        return privateKey != null && !privateKey.isBlank();
    }

    public String uploadImage(UUID lotId, MultipartFile file, String ext) throws IOException {
        String fileName = lotId + ext;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBasicAuth(privateKey,""); // ImageKit uses Private Key as username, empty password

        ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()){
            @Override
            public  String getFilename() {
                return fileName;
            }
        };

        MultiValueMap<String , Object> body = new LinkedMultiValueMap<>();
        body.add("file",fileResource);
        body.add("fileName",fileName);
        body.add("folder",folder);
        body.add("useUniqueFileName","false");


        HttpEntity<MultiValueMap<String,Object>> requestEntity = new HttpEntity<>(body,headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(uploadUrl,requestEntity,Map.class);

        if (response.getBody() == null || response.getBody().get("url") == null){
            throw new RuntimeException("ImageKit upload succeeded but returned no URL");
        }

        String cdnUrl = response.getBody().get("url").toString();

        log.info("Uploaded lot {} image to ImageKit: {}", lotId, cdnUrl);
        return cdnUrl;

    }
}
