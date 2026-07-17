package org.strickland.vcard;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

import javax.imageio.ImageIO;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

public class QrUtil {

    public static void main(String[] args) throws Exception {
        //QrUtil.generateQRCodeFile("/home/bob/Documents/testLIcard.png", "https://www.linkedin.com/in/robert-strickland-7077881b/", "linkedin2.png", 350);
        QrUtil.generateQRCodeFile("/home/bob/Documents/cerno.png", "otpauth://totp/Cerno:test?secret=JKDHFEW3322HDJZHCOISOISAOIW323HH&issuer=fOOBAR", 
        		"/home/bob/Documents/foobar_mark_e.png", 
        		350);

    }

    public static void generateQRCodeFile(String path, String data, int size) throws WriterException, IOException {
    	
    	byte[] pngImageByteArray = getQRCodeImage(data, size);
        try {
            Files.write(Paths.get(path), pngImageByteArray);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void generateQRCodeFile(String path, String data, String logo, int size) throws WriterException, IOException {
    	
    	byte[] pngImageByteArray = getQRCodeImage(data, logo, size);
        try {
            Files.write(Paths.get(path), pngImageByteArray);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    
    public static byte[] getQRCodeImage(String text, int size) {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = null;
		try {
			bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, size, size);
			
		} catch (WriterException e) {
			e.printStackTrace();
		}
        try (ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream()) {
            try {
				MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
			} catch (IOException e) {
				e.printStackTrace();
			}
            return pngOutputStream.toByteArray();
        } catch (IOException e1) {
			e1.printStackTrace();
			return null;
		}
    }
    
    

    public static byte[] getQRCodeImage(String content, String fileName, int size) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size,
                    Map.of(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H,
                            EncodeHintType.MARGIN, 1));
            BufferedImage qrImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    qrImage.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            BufferedImage logo = null;

            File logoFile = new File(fileName);
    		try {
    			logo = ImageIO.read(logoFile);
    		} catch (Exception e) {
    			e.printStackTrace();
    		} 
    		if (logo == null) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                MatrixToImageWriter.writeToStream(bitMatrix, "PNG", out);
                return out.toByteArray();
    		} else {
				int targetSize = size / 4;
				if (targetSize < logo.getHeight() || targetSize < logo.getWidth()) {
					int newHeight = 0;
					int newWidth  = 0;
					if (logo.getHeight() > logo.getWidth()) {
						newHeight = targetSize;
						double doubleWidth = logo.getWidth();
						double doubleHeight = logo.getHeight();
						double doubleNewHeight = newHeight;
						double dd  = doubleWidth * (doubleNewHeight / doubleHeight);
						newWidth  = (int) Math.round(dd);
					} else {
						newWidth = targetSize;
						double doubleWidth = logo.getWidth();
						double doubleHeight = logo.getHeight();
						double doubleNewWidth = newWidth;
						double dd  = doubleHeight * (doubleNewWidth  / doubleWidth);
						newHeight = (int) Math.round(dd);
					}
			        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
			        Graphics2D g2d = resizedImage.createGraphics();
			        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			        g2d.drawImage(logo, 0, 0, newWidth, newHeight, null);
			        g2d.dispose();
			        logo = resizedImage;
				}
		        int deltaHeight = size - logo.getHeight();
		        int deltaWidth = size - logo.getWidth();
		        
		        BufferedImage combined = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
		        Graphics2D g2 = (Graphics2D) combined.getGraphics();
		        g2.drawImage(qrImage, 0, 0, null);
		        
		        // Draw logo in the center (Ensure logo takes up < 30% of the code)
		        g2.drawImage(logo, (deltaWidth / 2), (deltaHeight / 2), logo.getWidth(), logo.getHeight(), null);
		        g2.dispose();
		        
		        ByteArrayOutputStream baos = new ByteArrayOutputStream();
		        try {
					ImageIO.write(combined, "png", baos);
				} catch (IOException e) {
					e.printStackTrace();
				} 
		        return baos.toByteArray();
			}
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("QR generation failed", e);
        }
    }

    
}
