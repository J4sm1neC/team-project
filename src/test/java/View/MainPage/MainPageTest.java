package View.MainPage;

import org.junit.Test;

import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;

import static org.junit.Assert.assertNotNull;

public class MainPageTest {
    @Test
    public void loadsBundledProfilePicturesByFilename() throws Exception {
        URL imageUrl = MainPage.resolveImageUrl("a1.jpg");

        assertNotNull(imageUrl);
        BufferedImage image = ImageIO.read(imageUrl);
        assertNotNull(image);
    }

    @Test
    public void loadsBundledProfilePicturesFromResourcesPath() throws Exception {
        URL imageUrl = MainPage.resolveImageUrl("Resources/pfp/a2.jpg");

        assertNotNull(imageUrl);
        BufferedImage image = ImageIO.read(imageUrl);
        assertNotNull(image);
    }
}
