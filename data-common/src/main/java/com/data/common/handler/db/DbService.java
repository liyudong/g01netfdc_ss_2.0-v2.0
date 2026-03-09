package com.data.common.handler.db;

import com.data.common.bean.common.SqlParamBean;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.*;

/**
 * @author liyudong
 * @version 1.0
 * @description 数据库操作
 * @date 2023/10/23 14:10:50
 */
@Service("db_service")
public class DbService {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    /**
     *
     * @param sql
     * @param paramsList
     * @param isReturn
     * @return
     */
   // todo 需要完善参数处理
    public  List<Map<String, Object>>  executeSql(String sql, List<SqlParamBean> paramsList, boolean isReturn) {
       List<Map<String, Object>> list = new ArrayList<>();
        try (SqlSession session = sqlSessionFactory.openSession(); Connection con = session.getConnection();) {


            try (PreparedStatement statement = con.prepareStatement(sql)) {
                if (paramsList != null && !paramsList.isEmpty()) {
                    for (int i = 0; i < paramsList.size(); i++) {
                        if (paramsList.get(i).getType().equals("varchar")) {

                            statement.setString(i + 1, paramsList.get(i).getValue()==null?"":paramsList.get(i).getValue().toString());
                        }
                        if (paramsList.get(i).getType().equals("double")) {
                            BigDecimal value = (BigDecimal) (paramsList.get(i).getValue());

                            statement.setBigDecimal(i + 1, value);
                        }
                        if (paramsList.get(i).getType().equals("long")) {
                            statement.setLong(i, (Long) paramsList.get(i).getValue());
                        }



                    }
                }
                if (isReturn) {
                    try (ResultSet rs = statement.executeQuery()) {
                        ResultSetMetaData metaRowData = rs.getMetaData();
                        int columnCount = metaRowData.getColumnCount();
                        Map<Integer, String> colummMap = new LinkedHashMap<>();
                        for (int i = 0; i < columnCount; i++) {
                            colummMap.put(i, metaRowData.getColumnName(i + 1));
                        }

                        while (rs.next()) {
                            Map<String, Object> resultMap = new LinkedHashMap<>();
                            list.add(resultMap);
                            colummMap.forEach((a,b)->{
                                try{
                                    resultMap.put(b,rs.getObject(b));
                                }catch (Exception e){

                                    e.printStackTrace();
                                }

                            });

                        }
                    }
                } else {
                    statement.executeUpdate();
                    con.commit();
                }


            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
  public boolean exitsTable(String tableName){

      String sql = "SELECT 1\n" +
              "    FROM sys.tables\n" +
              "    WHERE name = '" + tableName + "'";
      List<Map<String, Object>> resultMap = executeSql(sql, null, true);
      if (resultMap.isEmpty()) {
          return false;
      }
      return true;

  }
}
