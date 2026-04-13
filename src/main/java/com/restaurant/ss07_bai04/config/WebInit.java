package com.restaurant.ss07_bai04.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.jspecify.annotations.Nullable;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import java.io.File;

public class WebInit extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?> @Nullable [] getRootConfigClasses() {
        return new Class[0];
    }

    @Override
    protected Class<?> @Nullable [] getServletConfigClasses() {
        return new Class[]{WebConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        long maxFileSize = 1024 * 1024 * 2;
        long maxRequestSize = 1024 * 1024 * 2;
        int fileSizeThreshold = 0;
        String tempLocation = "C:/RikkeiFood_Temp/";

        File tempDir = new File(tempLocation);
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }

        MultipartConfigElement multipartConfig = new MultipartConfigElement(
                tempLocation,
                maxFileSize,
                maxRequestSize,
                fileSizeThreshold
        );
        registration.setMultipartConfig(multipartConfig);
    }
}
