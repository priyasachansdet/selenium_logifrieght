package testCases;

import org.testng.annotations.Factory;

import configproperties.PropertiesFileReader;

public class RunInboundFTLFactory {

	@Factory
	public Object[] createInstances() {

		// 🔹 Read number of executions from config.properties
		String runsStr = PropertiesFileReader.getProperty("NumberofExecutions");

		// 🔹 Default value (fallback)
		int runs = 100;

		try {
			runs = Integer.parseInt(runsStr);
		} catch (Exception e) {
			System.out.println(
					"Invalid NumberofExecutions value in properties file. Using default: " + runs
			);
		}

		// 🔹 Create test instances dynamically
		Object[] tests = new Object[runs];
		for (int i = 0; i < runs; i++) {
			tests[i] = new InboundFTLConsignmentFlow100Times(i + 1);
		}

		return tests;
	}
}