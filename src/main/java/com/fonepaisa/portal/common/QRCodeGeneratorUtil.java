package com.fonepaisa.portal.common;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.apache.log4j.Logger;

import com.fonepaisa.portal.exception.PortalException;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

public class QRCodeGeneratorUtil {
	static Logger log = Logger.getLogger(QRCodeGeneratorUtil.class.getName());
	
	public static void generateQrCode(int size, String qr_content, String format,
			ByteArrayOutputStream out,String fgColor ,String bgColor ) throws PortalException{
		try {
			
			
			Map<EncodeHintType, Object> hintMap = new EnumMap<EncodeHintType, Object>(EncodeHintType.class);
			hintMap.put(EncodeHintType.CHARACTER_SET, "UTF-8");
			
			// Now with zxing version 3.2.1 you could change border size (white border size to just 1)
			hintMap.put(EncodeHintType.MARGIN, 1); /* default = 4 */
			hintMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
 
			QRCodeWriter qrCodeWriter = new QRCodeWriter();
			BitMatrix byteMatrix = qrCodeWriter.encode(qr_content, BarcodeFormat.QR_CODE, size,
					size, hintMap);
			int CrunchifyWidth = byteMatrix.getWidth();
			BufferedImage image = new BufferedImage(CrunchifyWidth, CrunchifyWidth,
					BufferedImage.TYPE_INT_RGB);
			image.createGraphics();
 
			Graphics2D graphics = (Graphics2D) image.getGraphics();

			Boolean bgDefault = true;
			if(bgColor!=null){
				String[] bgColorsArr = bgColor.split(Pattern.quote(","));
				if(bgColorsArr.length==3){
					try{
						Color backgroundColor = new Color(Integer.parseInt(bgColorsArr[0])
							, Integer.parseInt(bgColorsArr[1]), Integer.parseInt(bgColorsArr[2]));
					graphics.setColor(backgroundColor);
					bgDefault = false;
					log.info("bg custom color set "+backgroundColor);
					log.info("fg custom color set "+bgColor);
					}catch(Exception e){
						e.printStackTrace();
					}
				}
			}
			if(bgDefault){
				graphics.setColor(Color.BLACK);
			}

			graphics.fillRect(0, 0, CrunchifyWidth, CrunchifyWidth);
			Boolean fgDefault = true;
			if(fgColor!=null){
				String[] fgColorsArr = fgColor.split(Pattern.quote(","));
				if(fgColorsArr.length==3){
					try{
						Color foregroundColor = new Color(Integer.parseInt(fgColorsArr[0])
							, Integer.parseInt(fgColorsArr[1]), Integer.parseInt(fgColorsArr[2]));
					graphics.setColor(foregroundColor);
					fgDefault = false;
					log.info("fg custom color set "+foregroundColor);
					log.info("fg custom color set "+fgColor);
					}catch(Exception e){
						e.printStackTrace();
					}
				}
			}
			if(fgDefault){
				graphics.setColor(Color.WHITE);
			}
			
 
			for (int i = 0; i < CrunchifyWidth; i++) {
				for (int j = 0; j < CrunchifyWidth; j++) {
					if (byteMatrix.get(i, j)) {
						graphics.fillRect(i, j, 1, 1);
					}
				}
			}
			ImageIO.write(image, format, out);
		} catch (WriterException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		} catch (IOException e) {
			log.error(LoggerUtil.getStackTrace(e));
			throw new PortalException(PortalException.SYSTEM_ERROR);
		}
	}
}
