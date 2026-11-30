/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data;

import business.Game;
import java.math.BigDecimal;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.sql.Date;
import java.util.LinkedHashMap;
import javax.naming.NamingException;

/**
 *
 * @author leo21
 */
public class GameDA {

    public static int insertGame(Game game) throws NamingException, SQLException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "INSERT INTO games (user_id, title, description, price, release_date, released, coverart, game_filepath) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        ps = connection.prepareStatement(
                query,
                Statement.RETURN_GENERATED_KEYS
        );

        // Handle possible null date
        Date releaseDate = game.getReleaseDate() != null ? Date.valueOf(game.getReleaseDate()) : null;

        ps.setInt(1, game.getUserID());
        ps.setString(2, game.getGameTitle());
        ps.setString(3, game.getGameDescription());
        ps.setBigDecimal(4, game.getGamePrice());
        ps.setDate(5, releaseDate);
        ps.setBoolean(6, game.isReleased());
        ps.setBytes(7, game.getCoverArt());
        ps.setString(8, game.getGameFilePath());

        int rows = ps.executeUpdate();

        rs = ps.getGeneratedKeys();

        int generatedID = 0;
        if (rs.next()) {
            generatedID = rs.getInt(1);
            game.setGameID(generatedID);
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return generatedID;
    }

    public static int updateGame(
            int oldGameID,
            String newTitle,
            String newDescription,
            BigDecimal newPrice,
            LocalDate newReleaseDate,
            boolean newIsReleased,
            byte[] newCoverArt,
            String newGameFilePath
    ) throws NamingException, SQLException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query = "UPDATE games SET "
                + "title = ?, "
                + "description = ?, "
                + "price = ?, "
                + "release_date = ?, "
                + "released = ?, "
                + "coverart = ?, "
                + "game_filepath = ? "
                + "WHERE game_id = ?";

        ps = connection.prepareStatement(query);

        ps.setString(1, newTitle);
        ps.setString(2, newDescription);
        ps.setBigDecimal(3, newPrice);
        ps.setDate(4, Date.valueOf(newReleaseDate));
        ps.setBoolean(5, newIsReleased);
        ps.setBytes(6, newCoverArt);
        ps.setString(7, newGameFilePath);
        ps.setInt(8, oldGameID);

        int rows = ps.executeUpdate();

        ps.close();
        pool.freeConnection(connection);

        return rows;

    }

    public static int deleteGame(int gameID) throws NamingException, SQLException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query = "DELETE FROM games "
                + "WHERE game_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, gameID);

        return ps.executeUpdate();

    }

    public static LinkedHashMap<Integer, Game> selectAllGames() throws NamingException, SQLException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query = "SELECT * FROM games";

        ps = connection.prepareStatement(query);

        rs = ps.executeQuery();

        LinkedHashMap<Integer, Game> games = new LinkedHashMap<>();
        while (rs.next()) {
            Integer gameID = rs.getInt("game_id");
            Integer userID = rs.getInt("user_id");
            String gameTitle = rs.getString("title");
            String gameDescription = rs.getString("description");
            BigDecimal gamePrice = rs.getBigDecimal("price");
            LocalDate releaseDate = rs.getDate("release_date") != null
                    ? rs.getDate("release_date").toLocalDate() : null;
            Boolean released = rs.getBoolean("released");
            byte[] coverArt = rs.getBytes("coverart");
            String gameFilePath = rs.getString("game_filepath");

            Game game = new Game(gameID, userID, gameTitle, gameDescription, gamePrice, releaseDate, released, coverArt, gameFilePath);

            // Insert tags and gallery images to game
            game.setGameTags(TagDA.selectAllGameTags(gameID));
            game.setGalleryImages(selectGameGalleryImages(gameID));

            games.put(game.getGameID(), game);
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return games;

    }

    public static LinkedHashMap<Integer, Game> selectGamesByUserID(int userID) throws NamingException, SQLException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "SELECT * FROM games "
                + "WHERE user_id = ?";

        ps = connection.prepareStatement(query);
        ps.setInt(1, userID);
        rs = ps.executeQuery();

        LinkedHashMap<Integer, Game> games = new LinkedHashMap<>();
        while (rs.next()) {
            Integer gameID = rs.getInt("game_id");
            String gameTitle = rs.getString("title");
            String gameDescription = rs.getString("description");
            BigDecimal gamePrice = rs.getBigDecimal("price");
            LocalDate releaseDate = rs.getDate("release_date") != null
                    ? rs.getDate("release_date").toLocalDate() : null;
            Boolean released = rs.getBoolean("released");
            byte[] coverArt = rs.getBytes("coverart");
            String gameFilePath = rs.getString("game_filepath");

            Game game = new Game(gameID, userID, gameTitle, gameDescription, gamePrice, releaseDate, released, coverArt, gameFilePath);

            // Insert tags and gallery images to game
            game.setGameTags(TagDA.selectAllGameTags(gameID));
            game.setGalleryImages(selectGameGalleryImages(gameID));

            games.put(game.getGameID(), game);
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return games;

    }

    public static Game selectGame(int gameID) throws NamingException, SQLException {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        String query = "";

        query = "SELECT * FROM games "
                + "WHERE game_id = ?;";

        ps = connection.prepareStatement(query);
        ps.setInt(1, gameID);
        rs = ps.executeQuery();
        Game game = null;
        if (rs.next()) {
            Integer userID = rs.getInt("user_id");
            String gameTitle = rs.getString("title");
            String gameDescription = rs.getString("description");
            BigDecimal gamePrice = rs.getBigDecimal("price");
            LocalDate releaseDate = rs.getDate("release_date") != null
                    ? rs.getDate("release_date").toLocalDate() : null;
            Boolean released = rs.getBoolean("released");
            byte[] coverArt = rs.getBytes("coverart");
            String gameFilePath = rs.getString("game_filepath");

            game = new Game(
                    gameID,
                    userID,
                    gameTitle,
                    gameDescription,
                    gamePrice,
                    releaseDate,
                    released,
                    coverArt,
                    gameFilePath);

            // Insert tags and gallery images to game
            game.setGameTags(TagDA.selectAllGameTags(gameID));
            game.setGalleryImages(selectGameGalleryImages(gameID));
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return game;
    }

    // Cover Images
    public static byte[] selectCoverImage(int gameID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "SELECT coverart "
                + "FROM games "
                + "WHERE game_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, gameID);

        rs = ps.executeQuery();

        byte[] coverImage = null;

        if (rs.next()) {
            coverImage = rs.getBytes("coverart");
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return coverImage;
    }

    /*
    * Gallery Images
     */
    public static int insertGalleryImages(int gameID, byte[][] images)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query
                = "INSERT INTO gallery_images (game_id, image) "
                + "VALUES (?, ?)";

        ps = connection.prepareStatement(query);

        for (byte[] image : images) {

            Blob imageBlob = connection.createBlob();
            imageBlob.setBytes(1, image);

            ps.setInt(1, gameID);

            ps.setBlob(2, imageBlob);

            ps.addBatch();
        }

        int[] rows = ps.executeBatch();

        ps.close();
        pool.freeConnection(connection);

        return rows.length;
    }

    public static int insertGalleryImage(int gameID, byte[] image)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query
                = "INSERT INTO gallery_images (game_id, image) "
                + "VALUES (?, ?)";

        ps = connection.prepareStatement(query);

        Blob imageBlob = connection.createBlob();
        imageBlob.setBytes(1, image);

        ps.setInt(1, gameID);

        ps.setBlob(2, imageBlob);

        ps.addBatch();

        int[] rows = ps.executeBatch();

        ps.close();
        pool.freeConnection(connection);

        return rows.length;
    }

    public static int deleteGalleryImage(int galleryImageID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query
                = "DELETE FROM gallery_images "
                + "WHERE gallery_image_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, galleryImageID);

        int rows = ps.executeUpdate();

        ps.close();
        pool.freeConnection(connection);

        return rows;
    }

    public static int updateGalleryImage(int galleryImageID, byte[] image)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query
                = "UPDATE gallery_images "
                + "SET image = ? "
                + "WHERE gallery_image_id = ?";

        ps = connection.prepareStatement(query);

        ps.setBytes(1, image);
        ps.setInt(2, galleryImageID);

        int rows = ps.executeUpdate();

        ps.close();
        pool.freeConnection(connection);

        return rows;
    }

    public static int deleteGameGalleryImages(int gameID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query
                = "DELETE FROM gallery_images "
                + "WHERE game_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, gameID);

        int rows = ps.executeUpdate();

        ps.close();
        pool.freeConnection(connection);

        return rows;
    }

    public static byte[] selectGalleryImage(int galleryImageID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "SELECT image "
                + "FROM gallery_images "
                + "WHERE gallery_image_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, galleryImageID);

        rs = ps.executeQuery();

        byte[] image = null;

        if (rs.next()) {
            image = rs.getBytes("image");
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return image;
    }

    public static LinkedHashMap<Integer, byte[]> selectGameGalleryImages(int gameID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query
                = "SELECT gallery_image_id, image "
                + "FROM gallery_images "
                + "WHERE game_id = ?";

        ps = connection.prepareStatement(query);

        ps.setInt(1, gameID);

        rs = ps.executeQuery();

        LinkedHashMap<Integer, byte[]> images = new LinkedHashMap<>();

        while (rs.next()) {

            int galleryImageID = rs.getInt("gallery_image_id");
            byte[] image = rs.getBytes("image");

            images.put(galleryImageID, image);
        }

        rs.close();
        ps.close();
        pool.freeConnection(connection);

        return images;
    }

    public static boolean galleryImageBelongsToGame(
            int imageID, int gameID)
            throws NamingException, SQLException {

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();

        String query
                = "SELECT 1 FROM gallery_images "
                + "WHERE gallery_image_id = ? AND game_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, imageID);
            ps.setInt(2, gameID);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } finally {
            pool.freeConnection(connection);
        }
    }
}
