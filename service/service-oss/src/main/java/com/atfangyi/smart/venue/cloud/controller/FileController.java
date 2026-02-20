package com.atfangyi.smart.venue.cloud.controller;

/*
 * @Author:  方毅
 * @date:  2025/9/25 16:08
 */
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.service.OssService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/oss/file")
public class FileController {

  @Autowired
  private OssService  ossService;

  @PostMapping("/IdCard/Upload")
  public R  IdCardUpload(MultipartFile file){
     String  showPath= ossService.IdCardUpload(file);
     return  R.ok("path",showPath);
  }

}
