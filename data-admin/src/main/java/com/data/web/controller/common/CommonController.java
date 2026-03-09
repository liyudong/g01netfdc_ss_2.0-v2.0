package com.data.web.controller.common;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
import com.data.common.config.Global;
import com.data.common.config.ServerConfig;
import com.data.common.constant.Constants;
import com.data.common.core.domain.AjaxResult;
import com.data.common.utils.StringUtils;
import com.data.common.utils.file.FileUploadUtils;
import com.data.common.utils.file.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.regex.Matcher;

/**
 * 通用请求处理
 *
 * @author liuhaochen
 */
@Controller
public class CommonController {
    private static final Logger log = LoggerFactory.getLogger(CommonController.class);

    @Autowired
    private ServerConfig serverConfig;

    /**
     * 通用下载请求
     *
     * @param fileName 文件名称
     * @param delete   是否删除
     */
    @GetMapping("common/download")
    public void fileDownload(String fileName, Boolean delete, HttpServletResponse response, HttpServletRequest request) {
        try {
            if (!FileUtils.isValidFilename(fileName)) {
                throw new Exception(StringUtils.format("文件名称({})非法，不允许下载。 ", fileName));
            }
            String realFileName = System.currentTimeMillis() + fileName.substring(fileName.indexOf("_") + 1);
            String filePath = Global.getDownloadPath() + fileName;

            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");
            response.setHeader("Content-Disposition",
                    "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, realFileName));
            FileUtils.writeBytes(filePath, response.getOutputStream());
            if (delete) {
                FileUtils.deleteFile(filePath);
            }
        } catch (Exception e) {
            log.error("下载文件失败", e);
        }
    }

    /**
     * 通用下载单个文件请求
     *
     * @param filePath 文件名称包含路径
     */
    @PostMapping("common/one/download")
    public void oneFileDownload(String filePath, String fileType, HttpServletResponse response, HttpServletRequest request) {
        try {

            // todo 压缩下载
            File file = new File(filePath);
            // 如果是个文件夹的话压缩文件并返回；
            if (file.isDirectory()) {
                String zipFilePath = filePath + ".zip";
                File zipFile = new File(zipFilePath);
                // 存在则删除；
                if (zipFile.exists()) {
                    FileUtil.del(zipFile);
                }
                // 开始压缩
                ZipUtil.zip(filePath, zipFilePath);
                filePath = zipFilePath;
            }
            log.info("下载文件:" + filePath);
            response.setCharacterEncoding("utf-8");
            response.setContentType("multipart/form-data");

            String realFileName = filePath.substring(filePath.lastIndexOf("/") + 1);
            response.setHeader("Content-Disposition",
                    "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, realFileName));

            FileUtils.writeBytes(filePath, response.getOutputStream());

        } catch (Exception e) {
            log.error("下载文件失败", e);
        }
        return;
    }

    @PostMapping("common/isfileexists")
    @ResponseBody
    public AjaxResult isFileExists(@RequestParam String filePath) {
        try {
            File file = new File(filePath);
            if (FileUtil.isDirectory(filePath)) {
                return AjaxResult.success();
            }

            if (!file.exists()) {
                return AjaxResult.warn("文件[" + filePath + "]不存在");
            }

        } catch (Exception e) {
            log.error("文件是否存在检查失败,请检查文件路径!", e);
        }
        return AjaxResult.success();
    }

    /**
     * 通用上传请求
     */
    @PostMapping("/common/upload")
    @ResponseBody
    public AjaxResult uploadFile(MultipartFile file) throws Exception {
        try {
            // 上传文件路径
            String filePath = Global.getUploadPath();
            // 上传并返回新文件名称
            String fileName = FileUploadUtils.upload(filePath, file);
            String url = serverConfig.getUrl() + fileName;
            AjaxResult ajax = AjaxResult.success();
            ajax.put("fileName", fileName);
            ajax.put("url", url);
            return ajax;
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 本地资源通用下载
     */
    @GetMapping("/common/download/resource")
    public void resourceDownload(String resource, HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        // 本地资源路径
        String localPath = Global.getProfile();
        // 数据库资源地址
        String downloadPath = localPath + StringUtils.substringAfter(resource, Constants.RESOURCE_PREFIX);
        // 下载名称
        String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
        response.setCharacterEncoding("utf-8");
        response.setContentType("multipart/form-data");
        response.setHeader("Content-Disposition",
                "attachment;fileName=" + FileUtils.setFileDownloadHeader(request, downloadName));
        FileUtils.writeBytes(downloadPath, response.getOutputStream());
    }
}
