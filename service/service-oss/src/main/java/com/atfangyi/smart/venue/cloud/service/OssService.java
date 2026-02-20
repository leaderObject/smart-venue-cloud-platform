package com.atfangyi.smart.venue.cloud.service;

/*
 * @Author:  方毅
 * @date:  2025/9/25 16:09
 */

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.EnvironmentVariableCredentialsProvider;
import com.aliyuncs.exceptions.ClientException;
import com.atfangyi.smart.venue.cloud.prop.OssProperties;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@Service
public class OssService {

    @Autowired
    private OssProperties ossProperties;

    public String IdCardUpload(MultipartFile file) {
        // Endpoint以华东1（杭州）为例，其它Region请按实际情况填写。
        String endpoint = ossProperties.getEndpoint();
        // 从环境变量中获取访问凭证。运行本代码示例之前，请确保已设置环境变量OSS_ACCESS_KEY_ID和OSS_ACCESS_KEY_SECRET。
        EnvironmentVariableCredentialsProvider credentialsProvider = null;
        try {
            credentialsProvider = CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();
        } catch (ClientException e) {
            throw new RuntimeException(e);
        }
        // 填写Bucket名称，例如examplebucket。
        String bucketName =  ossProperties.getBucketName();
        // 填写Object完整路径，完整路径中不能包含Bucket名称，例如exampledir/exampleobject.txt。
        //获取文件类型
        String originalFilename = file.getOriginalFilename();
        String FileName = UUID.randomUUID().toString().replaceAll("-","")+System.currentTimeMillis()+ originalFilename.substring(originalFilename.lastIndexOf("."));
        String objectName = "yygh/"+ DateTime.now().toString("yyyy-MM-dd")+"/"+FileName;

        // 创建OSSClient实例。当OSSClient实例不再使用时，调用shutdown方法以释放资源。
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        OSS ossClient = new OSSClientBuilder().build(endpoint, credentialsProvider, clientBuilderConfiguration);

        try {
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(file.getBytes()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
        return String.format("https://%s.%s/%s", bucketName, endpoint.replace("https://", ""), objectName);
    }
}
