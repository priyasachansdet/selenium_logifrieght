package configproperties;

import org.testng.Assert;
import org.testng.annotations.Test;

public class PropertiesFileReaderTest {

    @Test
    public void getIntPropertyReturnsConfiguredValue() {
        Assert.assertEquals(PropertiesFileReader.getIntProperty("consignment.count", 1), 2);
    }

    @Test
    public void getIntPropertyReturnsDefaultWhenMissing() {
        Assert.assertEquals(PropertiesFileReader.getIntProperty("missing.int.property", 1), 1);
    }
}

