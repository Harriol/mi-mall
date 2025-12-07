package com.haina.mall.service;

import com.google.gson.Gson;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.DefaultPutRet;
import com.qiniu.util.Auth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.InputStream;

@Service
public class UploadService {
    @Value("${qiniu.ak}")
    private String key;
    @Value("${qiniu.sk}")
    private String sk;
    @Value("${qiniu.bucket}")
    private String bucket;

    private UploadManager uploadManager;
    private String token;

    //PostConstruct标注的方法会在程序启动后自动执行，且只执行一次
    @PostConstruct
    public void init(){
        Auth auth = Auth.create(key, sk);
        token = auth.uploadToken(bucket);
        Configuration cfg = new Configuration(Region.huanan());
        cfg.resumableUploadAPIVersion = Configuration.ResumableUploadAPIVersion.V2;
        uploadManager = new UploadManager(cfg);
    }


    public String upload(InputStream in, String filename){
        try {
            //11.11.jpg
            String[] arr = filename.split("\\.");
            String suffix = arr[arr.length-1];
            String name = System.currentTimeMillis() + "." + suffix;
            Response res = uploadManager.put(in, name, token, null, null);
            DefaultPutRet putRet = new Gson().fromJson(res.bodyString(), DefaultPutRet.class);

            return "http://t5ec34oph.hn-bkt.clouddn.com/"+name;
        } catch (QiniuException e) {
            e.printStackTrace();
        }
        return null;
    }

}
