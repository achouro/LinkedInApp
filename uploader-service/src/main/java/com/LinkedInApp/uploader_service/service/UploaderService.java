package com.LinkedInApp.uploader_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


public interface UploaderService {

    String upload(MultipartFile file) throws IOException;
}
