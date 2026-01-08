/*
 * package com.SpringBoost.cafe_house.Handler; import
 * org.springframework.context.annotation.Configuration; import
 * org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
 * import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
 * 
 * @Configuration public class ResourceHandler implements WebMvcConfigurer {
 * 
 * private static final String UPLOAD_DIR =
 * "C:/JWD_CoreJava/HardProject/HardProject/uploads/";
 * 
 * @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
 * // Map URL path /uploads/** to the physical folder
 * registry.addResourceHandler("/uploads/**") .addResourceLocations("file:///" +
 * UPLOAD_DIR); } }
 * 
 */