package com.foodrescue.javafx.examplefeature;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JdbcDonationDaoTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    @Test
    void findByCategoryUsesParameterizedPreparedStatement() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getInt("id")).thenReturn(1);
        when(resultSet.getString("food_name")).thenReturn("Apple");
        when(resultSet.getString("category")).thenReturn("Fruits");
        when(resultSet.getInt("quantity")).thenReturn(40);
        when(resultSet.getString("donor")).thenReturn("Fresh Mart");
        when(resultSet.getString("expiry_time")).thenReturn("2026-12-31");
        when(resultSet.getString("status")).thenReturn("Available");

        JdbcDonationDao dao = new JdbcDonationDao(dataSource);
        List<Donation> results = dao.findByCategory("Fruits");

        assertEquals(1, results.size());
        assertEquals("Apple", results.get(0).getFoodName());
        assertEquals(40, results.get(0).getQuantity());
        verify(statement).setString(1, "Fruits");
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void getTotalAvailableQuantityByCategoryReturnsGroupedMap() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getString("category")).thenReturn("Fruits", "Bakery");
        when(resultSet.getInt("total_qty")).thenReturn(190, 90);

        JdbcDonationDao dao = new JdbcDonationDao(dataSource);
        Map<String, Integer> totals = dao.getTotalAvailableQuantityByCategory();

        assertEquals(2, totals.size());
        assertEquals(190, totals.get("Fruits"));
        assertEquals(90, totals.get("Bakery"));
        verify(statement).setString(1, DonationStatus.AVAILABLE.getLabel());
    }

    @Test
    void updateStatusExecutesParameterizedUpdate() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(1);

        JdbcDonationDao dao = new JdbcDonationDao(dataSource);
        int rows = dao.updateStatus(5, DonationStatus.EXPIRED);

        assertEquals(1, rows);
        verify(statement).setString(1, "Expired");
        verify(statement).setInt(2, 5);
    }
}
