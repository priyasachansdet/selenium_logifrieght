package testCases;

import org.testng.annotations.Factory;

import configproperties.PropertiesFileReader;

public class RunInboundFTLFactory {

	  @Factory
	    public Object[] createInstances() {

	        // Read from properties file
	        String runsStr = PropertiesFileReader.getProperty("NumberofExecutions");

	        // Convert String to int, with default value 100 if something goes wrong
	        int runs = 5; // default
	        try {
	            runs = Integer.parseInt(runsStr);
	        } catch (NumberFormatException e) {
	            System.out.println("Invalid NumberofExecutions value in properties file. Using default: 100");
	        }

	        // Create array of test instances dynamically
	        Object[] tests = new Object[runs];
	        for (int i = 0; i < runs; i++) {
	            tests[i] = new InboundFTLConsignmentFlowTest100Times(i + 1); // class name must match test class
	        }

	        return tests;
	    }
}
