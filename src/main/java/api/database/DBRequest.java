package api.database;

import api.configs.Config;
import api.dao.AccountDao;
import api.dao.TransactionDao;
import api.dao.UserDao;
import api.models.TransactionType;

import lombok.Builder;
import lombok.Data;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class DBRequest {
    private RequestType requestType;
    private String table;
    private List<Condition> conditions;
    private Class<?> extractAsClass;

    public enum RequestType {
        SELECT,
        INSERT,
        UPDATE,
        DELETE
    }

    public <T> T extractAs(Class<T> clazz) {
        this.extractAsClass = clazz;
        return executeQuery(clazz); // исполнение sql запрос
    }

    private <T> T executeQuery(Class<T> clazz) {
        String sql = buildSQL();

        try (Connection connection = getConnection(); // соединение с бд
                PreparedStatement statement = connection.prepareStatement(sql)) {

            // Set parameters for conditions
            if (conditions != null) {
                for (int i = 0; i < conditions.size(); i++) {
                    statement.setObject(i + 1, conditions.get(i).getValue());
                }
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                if (clazz == UserDao.class) {
                    return (T) mapToUserDao(resultSet);
                }
                if (clazz == AccountDao.class) {
                    return (T) mapToAccountDao(resultSet);
                }
                if (clazz == TransactionDao.class) {
                    return (T) mapToTransactionDao(resultSet);
                }
                // Add more mappings as needed
                throw new UnsupportedOperationException(
                        "Mapping for " + clazz.getSimpleName() + " not implemented");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database query failed", e);
        }
    }

    private UserDao mapToUserDao(ResultSet resultSet)
            throws SQLException { // маппинг колонки к соответствующему userDAO
        if (resultSet.next()) {
            return UserDao.builder()
                    .id(resultSet.getLong("id"))
                    .username(resultSet.getString("username"))
                    .password(resultSet.getString("password"))
                    .role(resultSet.getString("role"))
                    .name(resultSet.getString("name"))
                    .build();
        }
        return null;
    }

    private AccountDao mapToAccountDao(ResultSet resultSet) throws SQLException {
        if (resultSet.next()) {
            return AccountDao.builder()
                    .id(resultSet.getLong("id"))
                    .accountNumber(resultSet.getString("account_number"))
                    .balance(resultSet.getFloat("balance")) // было getDouble
                    .customerId(resultSet.getLong("customer_id"))
                    .build();
        }
        return null;
    }

    private TransactionDao mapToTransactionDao(ResultSet resultSet) throws SQLException {
        if (resultSet.next()) {
            return TransactionDao.builder()
                    .id(resultSet.getLong("id"))
                    .amount(resultSet.getFloat("amount"))
                    .type(TransactionType.valueOf(resultSet.getString("type")))
                    .related_account_id(resultSet.getObject("related_account_id", Long.class))
                    .status(resultSet.getString("status"))
                    .fraudCheckRequired(resultSet.getBoolean("fraud_check_required"))
                    .build();
        }
        return null;
    }

    private String buildSQL() {
        StringBuilder sql = new StringBuilder();

        switch (requestType) {
            case SELECT:
                sql.append("SELECT * FROM ").append(table);
                if (conditions != null && !conditions.isEmpty()) {
                    sql.append(" WHERE ");
                    for (int i = 0; i < conditions.size(); i++) {
                        if (i > 0) {
                            sql.append(" AND ");
                        }
                        sql.append(conditions.get(i).getColumn())
                                .append(" ")
                                .append(conditions.get(i).getOperator())
                                .append(" ?");
                    }
                }
                break;
            default:
                throw new UnsupportedOperationException(
                        "Request type " + requestType + " not implemented");
        }

        return sql.toString();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                Config.getProperty("db.url"),
                Config.getProperty("db.username"),
                Config.getProperty("db.password"));
    }

    public static DBRequestBuilder builder() {
        return new DBRequestBuilder();
    }

    public static class DBRequestBuilder {
        private RequestType requestType;
        private String table;
        private List<Condition> conditions = new ArrayList<>();
        private Class<?> extractAsClass;

        public DBRequestBuilder requestType(RequestType requestType) {
            this.requestType = requestType;
            return this;
        }

        public DBRequestBuilder where(Condition condition) {
            this.conditions.add(condition);
            return this;
        }

        public DBRequestBuilder table(String table) {
            this.table = table;
            return this;
        }

        public <T> T extractAs(Class<T> clazz) { // аналогично вызову метода .build()
            this.extractAsClass = clazz;
            DBRequest request =
                    DBRequest.builder()
                            .requestType(requestType)
                            .table(table)
                            .conditions(conditions)
                            .extractAsClass(extractAsClass)
                            .build(); // его результат(билдера) это какой-то SQL запрос
            return request.extractAs(clazz);
        }
    }
}
