package cn.song.jpademo.core;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class QueryForm {
    //查询参数
    private Map<String, Object> params;
    private Integer pageNum;

    private Integer pageSize;

    public QueryForm (){
        params = new HashMap<String, Object>();
        pageNum = 1;
        pageSize = 10;
    }
}