package com.oriole.wp.util.JdbcTypeHandler;

import org.apache.ibatis.type.*;
import com.alibaba.fastjson.JSONObject;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedJdbcTypes(JdbcType.VARCHAR)
@MappedTypes(JSONObject.class)
public class JsonObjectTypeHandler extends BaseTypeHandler<JSONObject> {

    @Override
    public JSONObject getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parseJson(rs.getString(columnName));
    }

    @Override
    public JSONObject getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parseJson(rs.getString(columnIndex));
    }

    @Override
    public JSONObject getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parseJson(cs.getString(columnIndex));
    }

    private JSONObject parseJson(String jsonString) {
        if (jsonString == null || "".equals(jsonString)) {
            return new JSONObject();
        } else {
            return JSONObject.parseObject(jsonString);
        }
    }

    @Override
    public void setNonNullParameter(PreparedStatement preparedStatement, int i, JSONObject jsonObject, JdbcType jdbcType) throws SQLException {
        preparedStatement.setString(i,String.valueOf(jsonObject.toJSONString()));
    }
}