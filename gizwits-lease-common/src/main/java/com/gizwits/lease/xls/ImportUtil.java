package com.gizwits.lease.xls;

import javax.servlet.http.HttpServletResponse;
import java.io.*;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public class ImportUtil {
    public static void downloadTemplate(HttpServletResponse response, String template, String name) throws IOException {
        String fn = name + ".xls";
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        //对导出的文件名进行编码,防止出现乱码问题
        response.setHeader("Content-Disposition", "attachment;filename=" + new String(fn.getBytes("UTF-8"),"ISO-8859-1"));
        InputStream fis = null;
        try {
            fis = ImportUtil.class.getResourceAsStream("/import_template/" + template + ".xlsx");
            OutputStream outputStream = response.getOutputStream();
            byte data[] = new byte[1024];
            int len = 0;
            while ((len = fis.read(data)) > 0) {
                outputStream.write(data, 0, len);
            }
            outputStream.flush();
        } finally {
            if (fis != null) fis.close();
        }
    }

}
