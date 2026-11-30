/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data;

import business.Game;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import javax.naming.NamingException;

/**
 *
 * @author leo21
 */
public class WishlistDA {

    public static int insertWishlistGame(int userID, int gameID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query
                = "INSERT INTO wishlists (user_id, game_id) "
                + "VALUES (?, ?)";

        ps = connection.prepareStatement(query);

        ps.setInt(1, userID);
        ps.setInt(2, gameID);

        int rows = ps.executeUpdate();

        ps.close();
        pool.freeConnection(connection);

        return rows;
    }

    public static int deleteWishlistGame(int wishlistID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query
                = "DELETE FROM wishlists "
                + "WHERE wishlist_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, wishlistID);

        int rows = ps.executeUpdate();

        ps.close();
        pool.freeConnection(connection);

        return rows;
    }

    public static int deleteWishlistGame(int gameID, int userID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        int rows = 0;

        String query
                = "DELETE FROM wishlists "
                + "WHERE game_id = ? "
                + "AND user_id = ?";

        try {
            PreparedStatement ps = connection.prepareStatement(query);

            ps.setInt(1, gameID);
            ps.setInt(2, userID);

            rows = ps.executeUpdate();

            ps.close();

        } finally {
            pool.freeConnection(connection);
        }

        return rows;
    }
    
    public static int deleteWishlistGame(
            Connection connection, int userID, int gameID)
            throws SQLException {

        int rows = 0;

        String query
                = "DELETE FROM wishlists "
                + "WHERE game_id = ? "
                + "AND user_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, gameID);
            ps.setInt(2, userID);

            rows = ps.executeUpdate();
        }

        return rows;
    }

    public static Game selectWishlistGame(int wishlistID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "SELECT g.* "
                + "FROM wishlists w "
                + "JOIN games g ON w.game_id = g.game_id "
                + "WHERE w.wishlist_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, wishlistID);

        rs = ps.executeQuery();

        Game game = null;

        if (rs.next()) {

            game = new Game(
                    rs.getInt("game_id"),
                    rs.getInt("user_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getBigDecimal("price"),
                    rs.getDate("release_date") != null
                    ? rs.getDate("release_date").toLocalDate()
                    : null,
                    rs.getBoolean("released"),
                    rs.getBytes("coverart"),
                    rs.getString("game_filepath")
            );
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return game;
    }

    public static LinkedHashMap<Integer, Game> selectAllWishlistGames(int userID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "SELECT w.wishlist_id, g.* "
                + "FROM wishlists w "
                + "JOIN games g ON w.game_id = g.game_id "
                + "WHERE w.user_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, userID);

        rs = ps.executeQuery();

        LinkedHashMap<Integer, Game> games = new LinkedHashMap<>();

        while (rs.next()) {

            int wishlistID = rs.getInt("wishlist_id");

            Game game = new Game(
                    rs.getInt("game_id"),
                    rs.getInt("user_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getBigDecimal("price"),
                    rs.getDate("release_date") != null
                    ? rs.getDate("release_date").toLocalDate()
                    : null,
                    rs.getBoolean("released"),
                    rs.getBytes("coverart"),
                    rs.getString("game_filepath")
            );

            games.put(game.getGameID(), game);
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return games;
    }

    public static LinkedHashMap<Integer, Game> selectAllWishlistGames()
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "SELECT w.wishlist_id, g.* "
                + "FROM wishlists w "
                + "JOIN games g ON w.game_id = g.game_id";

        ps = connection.prepareStatement(query);

        rs = ps.executeQuery();

        LinkedHashMap<Integer, Game> games = new LinkedHashMap<>();

        while (rs.next()) {

            int wishlistID = rs.getInt("wishlist_id");

            Game game = new Game(
                    rs.getInt("game_id"),
                    rs.getInt("user_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getBigDecimal("price"),
                    rs.getDate("release_date") != null
                    ? rs.getDate("release_date").toLocalDate()
                    : null,
                    rs.getBoolean("released"),
                    rs.getBytes("coverart"),
                    rs.getString("game_filepath")
            );

            games.put(wishlistID, game);
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return games;
    }

    public static int countWishlists(int gameID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "SELECT COUNT(*) "
                + "FROM wishlists "
                + "WHERE game_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, gameID);

        rs = ps.executeQuery();

        int count = 0;

        if (rs.next()) {
            count = rs.getInt(1);
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return count;
    }

    public static boolean exists(int userID, int gameID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();

        String query
                = "SELECT 1 "
                + "FROM wishlists "
                + "WHERE user_id = ? AND game_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, userID);
            ps.setInt(2, gameID);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } finally {
            pool.freeConnection(connection);
        }
    }
}
