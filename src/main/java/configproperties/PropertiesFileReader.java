package configproperties;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class PropertiesFileReader {
	 private static final Properties properties = new Properties();

	    static {
	        try (FileInputStream fis = new FileInputStream(getConfigFilePath())) { 
	            properties.load(fis);
	        } catch (IOException e) {
	            System.err.println("Failed to load config.properties file: " + e.getMessage());
	            throw new RuntimeException("Could not load config.properties file", e);
	        }
	    }
	    
	    
	    static {
	        try (FileInputStream fis = new FileInputStream(getCredentialsConfigFilePath())) { 
	            properties.load(fis);
	        } catch (IOException e) {
	            System.err.println("Failed to load config.properties file: " + e.getMessage());
	            throw new RuntimeException("Could not load config.properties file", e);
	        }
	    } 
	    
	    private static String getConfigFilePath() {
		       
	        String baseDir = System.getProperty("user.dir");	     
	        return baseDir + File.separator + "src" + File.separator + "test" + File.separator +
	               "resources" + File.separator + "config.properties";
	    }
	    
	    
	    private static String getCredentialsConfigFilePath() {
		       
	        String basecredDir = System.getProperty("user.dir");	     
	        return basecredDir + File.separator + "src" + File.separator + "test" + File.separator +
	               "resources" + File.separator + "credConfig.properties";
	    }
	    
	    public static String getProperty(String key) {
	        String value = properties.getProperty(key);
	        return value == null ? null : value.trim();
	    }
	    
	    public static int getIntProperty(String key, int defaultValue) {
	    	String value = getProperty(key);
	    	if (value == null || value.isEmpty()) {
	    		return defaultValue;
	    	}
	    	try {
	    		return Integer.parseInt(value);
	    	} catch (NumberFormatException e) {
	    		throw new IllegalArgumentException("Invalid integer value for property '" + key + "': " + value, e);
	    	}
	    }

	    public static String getCreadProperty(String key) {
	        return getProperty(key);
	    }
}
