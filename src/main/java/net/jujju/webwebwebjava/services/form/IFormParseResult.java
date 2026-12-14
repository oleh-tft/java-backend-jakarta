package net.jujju.webwebwebjava.services.form;

import java.util.Map;
import org.apache.commons.fileupload2.core.FileItem;

/**
 *
 * @author Адмін
 */
public interface IFormParseResult {
    Map<String, String> getFields();
    Map<String, FileItem> getFiles();
}
