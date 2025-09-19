package com.exchange.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public class DbUtil {

    public static Connection getConnection() throws SQLException, IOException, ClassNotFoundException {
        Properties prop = new Properties();
        try (FileInputStream inputStream = new FileInputStream("/opt/tomcat11/config/app.properties")) {
            prop.load(inputStream);
        }
        String driver = prop.getProperty("driver");
        String url = prop.getProperty("url");
        Class.forName(driver);
        return DriverManager.getConnection(url);
    }

}
