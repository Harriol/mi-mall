package com.haina.mall.controller.admin;

import com.haina.mall.result.R;
import com.haina.mall.service.UploadService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@RestController
@RequestMapping("admin")
public class UploadController {
    @Resource
    private UploadService uploadService;

    @PostMapping("upload/file")
    public R upload(MultipartFile file) throws Exception{
        String name = file.getOriginalFilename();

        String url = uploadService.upload(file.getInputStream(), name);

        return R.ok(url);
    }

    @PostMapping("upload/files")
    public R uploadFiles(HttpServletRequest request) throws Exception{
        //创建CommonsMultipartResolver对象，用来判断请求是不是文件请求
        CommonsMultipartResolver resolver =
                new CommonsMultipartResolver(request.getSession().getServletContext());

        //如果不是上传文件的请求，则直接结束
        if(!resolver.isMultipart(request)){
            return null;
        }

        //把request对象转换成multipart对象，用来处理文件上传的逻辑
        MultipartHttpServletRequest multipart = (MultipartHttpServletRequest)request;

        //获取上传的所有文件名
        Iterator<String> names = multipart.getFileNames();

        List<String> imgs = new ArrayList<>();
        while (names.hasNext()){
            String name = names.next();
            //通过文件名，从请求中获取该文件的io流对象
            MultipartFile file = multipart.getFile(name);
            String url = uploadService.upload(file.getInputStream(), name);
            imgs.add(url);
        }

        return R.ok(imgs);
    }

}
