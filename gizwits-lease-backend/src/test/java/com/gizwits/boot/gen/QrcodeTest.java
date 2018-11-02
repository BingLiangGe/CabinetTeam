package com.gizwits.boot.gen;

import com.swetake.util.Qrcode;
import org.junit.runner.RunWith;
import org.springframework.boot.test.SpringApplicationConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by GaGi on 2017/8/29.
 */
public class QrcodeTest {
	public static void main(String[] args) {
		// String qrcodeHost = "http://lease.iotsdk.com";
		String qrcodeHost = "https://app.greenway.iotsdk.com";
		String[] snos = {
				"02216847714340379290",
				"10514785628129987724",
				"15658935293751804450",
				"26459806728753974962",
				"40669727157888254889",
				"41858578576897986543",
				"43005553962943825687",
				"43459614150646918603",
				"47857263579036043282",
				"68923579546128316591",
				"71962847067824196063",
				"84492101591878427070",
				"85158211593343635788",
				"85976053459477504969",
				"87567371696014040690",
				"89338498331390474260",
				"90341507138588263279",
				"90617181925050587244",
				"92050947799291967796",
				"95601696957905110637",
				"96440892960455497686"
		};
		for (String sno : snos) {
			String title = "sno:" + sno;
			String contentUrl = qrcodeHost + "/app/wx/init?deviceId=" + sno;
			createQrcodeForWeb(title, contentUrl, sno);
		}

	}

	private static Map<String, String> createQrcodeForWeb(String title, String contentUrl, String sno) {
		int width = 426;
		int height = 440;
		Qrcode qrcode = new Qrcode();
		qrcode.setQrcodeEncodeMode('M');
		qrcode.setQrcodeErrorCorrect('B');
		qrcode.setQrcodeVersion(7);
		byte[] content;
		try {
			content = contentUrl.getBytes("utf-8");
			BufferedImage bufImg = new BufferedImage(width, height,
					BufferedImage.TYPE_INT_RGB); // 图片的大小
			Graphics2D gs = bufImg.createGraphics();
			gs.setBackground(Color.WHITE);
			gs.clearRect(0, 0, width, height);
			gs.setColor(Color.black);

			if (content.length > 0 && content.length < 123) {
				boolean[][] codeOut = qrcode.calQrcode(content);
				for (int i = 0; i < codeOut.length; i++) {
					for (int j = 0; j < codeOut.length; j++) {
						if (codeOut[j][i]) {
							gs.fillRect(j * 9 + 6, i * 9 + 6, 9, 9);

						}
					}
				}
			}
			Font font = new Font("HelveticaNeue", Font.BOLD, 21);
			gs.setFont(font);
			FontMetrics fm = gs.getFontMetrics();
			int strWight = fm.stringWidth(title);
			int x = (width - strWight) / 2;

			//在这里写mac
			gs.drawString(title, x, 431);
			gs.dispose();
			bufImg.flush();
			String fileName = "G:/project/博力威/qrcode/" + sno + ".jpg";
			System.out.println("二维码创建在"+fileName);
			File f = new File(fileName);
			System.out.println("文件路径："+fileName);
			try {
				if (!f.exists()) {
					f.mkdirs();
				}
				f.createNewFile();
				ImageIO.write(bufImg, "jpg", f);
			} catch (IOException e) {
				e.printStackTrace();
				return null;
			}

			Map<String, String> map = new HashMap<>();
			map.put("content", contentUrl);
			map.put("fileName", fileName);
			return map;
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
			return null;
		}

	}
}
