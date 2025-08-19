package mg.ituprom16.utils;

import java.util.HashMap;
import java.util.Map;

public class ModelAndView {
    private String url;
    private Map<String, Object> data;

    public ModelAndView(String url) {
        this.url = url;
        this.data = new HashMap<>();
    }

    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Map<String, Object> getData() {
        return this.data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public void addObject(String key, Object valueObject) {
        this.data.put(key, valueObject);
    }

    public Object getObject(String keyString) {
        return this.data.get(keyString);
    }
}
