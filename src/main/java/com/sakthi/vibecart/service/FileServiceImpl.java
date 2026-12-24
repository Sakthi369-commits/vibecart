package com.sakthi.vibecart.service;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Override
    public String uploadImage(String path, @NonNull MultipartFile file) throws IOException {
        //File name of current(OG) file
        String originalFilename = file.getOriginalFilename();
        // changing original filename to a random unique filename
        // i.e mat.jpg --> 1234 -->> 1234.jpg
        String randomId = UUID.randomUUID().toString(); // 1234
        String fileName = randomId.concat(originalFilename.substring(originalFilename.lastIndexOf('.')));
        String filePath = path + File.separator + fileName;
        // check if path exists if not create
        File folder = new File(path);
        if(! folder.exists()){
            folder.mkdir();
        }
        //upload to server
        Files.copy(file.getInputStream(), Paths.get(filePath));

        //returning file name
        return fileName;
    }
}
