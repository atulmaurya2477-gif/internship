package com.college;

import java.io.File;
import java.nio.file.Files;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

public final class App {
    private App() {
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setHostname("localhost");
        tomcat.setBaseDir(Files.createTempDirectory("course-registration-tomcat").toString());
        tomcat.getConnector();

        File webapp = new File("src/main/webapp");
        if (!webapp.exists()) {
            webapp = new File("CourseRegistrationSystem/src/main/webapp");
        }
        if (!webapp.exists()) {
            throw new IllegalStateException("Webapp folder not found: " + webapp.getAbsolutePath());
        }
        Context context = tomcat.addWebapp("", webapp.getAbsolutePath());
        context.setParentClassLoader(App.class.getClassLoader());
        context.setJarScanner(new org.apache.tomcat.util.scan.StandardJarScanner());

        tomcat.start();
        System.out.println("Course Registration System started at http://localhost:" + port + "/");
        tomcat.getServer().await();
    }
}
