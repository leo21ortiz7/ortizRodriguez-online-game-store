/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import business.Game;
import business.Tag;
import business.User;
import data.GameDA;
import data.TagDA;
import data.UserDA;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.sql.SQLException;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.LinkedHashMap;
import java.io.IOException;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

/**
 *
 * @author leo21
 */
@MultipartConfig
public class Developer extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    private static final Logger LOG = Logger.getLogger(Public.class.getName());

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String url = "";
        String action = request.getParameter("action");

        HttpSession session = request.getSession();
        User myUser = (User) session.getAttribute("myUser");

        ArrayList errors = new ArrayList();

        // Verify that the user is logged in.
        if (myUser == null) {
            response.sendRedirect(request.getContextPath()
                    + "/Public?action=viewLogin");
            return;
        }

        try {
            // Verify developer role.
            if (!UserDA.hasRole(myUser.getUserID(), "DEVELOPER")) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Verify game ownership if a gameID was supplied.
            String gameIDParam = request.getParameter("gameID");

            if (gameIDParam != null && !gameIDParam.isBlank()) {

                int gameID;

                try {
                    gameID = Integer.parseInt(gameIDParam);
                } catch (NumberFormatException ex) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }

                Game game = GameDA.selectGame(gameID);

                if (game == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                if (game.getUserID() != myUser.getUserID()) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
            }

        } catch (SQLException | NamingException ex) {
            LOG.log(Level.SEVERE, "*** Authorization Error", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        if (action == null) {
            action = "viewDevHome";
        }

        switch (action) {
            case "viewDevHome": {
                url = "/developer/developerHome.jsp";
                break;
            }

            case "viewOwnProfile": {
                url = "/Private?action=viewDev&devID=" + myUser.getUserID();
                break;
            }

            case "viewNewGame": {
                url = "/developer/newGame.jsp";
                try {
                    request.setAttribute("tags", TagDA.selectAllTags());
                    request.setAttribute("showTagControls", true);
                } catch (SQLException | NamingException ex) {
                    errors.add("Server down. Try again later.");
                    LOG.log(Level.SEVERE, "*** Server Error", ex);
                }
                break;
            }

            case "viewUpdateGame": {
                url = "/developer/newGame.jsp";
                try {
                    Game game = GameDA.selectGame(Integer.parseInt(request.getParameter("gameID")));

                    if (game == null) {
                        errors.add("Game not found.");
                        url = "/Developer?action=viewDevHome";
                        break;
                    }

                    LinkedHashMap<Integer, Tag> gameTags = new LinkedHashMap();
                    gameTags = TagDA.selectAllGameTags(game.getGameID());

                    gameTags.forEach((id, tag) -> request.setAttribute("isChecked_".concat(id.toString()), true));

                    request.setAttribute("game", game);
                    request.setAttribute("isUpdate", true);
                    request.setAttribute("tags", TagDA.selectAllTags());
                    request.setAttribute("showTagControls", false);
                } catch (SQLException | NamingException ex) {
                    errors.add("Server down. Try again later.");
                    LOG.log(Level.SEVERE, "*** Server Error", ex);
                }
                break;
            }

            case "viewUpdateGallery": {
                url = "/developer/updateGallery.jsp";
                try {
                    String gameID = request.getParameter("gameID");
                    LinkedHashMap<Integer, byte[]> galleryImages = GameDA.selectGameGalleryImages(Integer.parseInt(gameID));
                    request.setAttribute("galleryImages", galleryImages);
                    request.setAttribute("gameID", gameID);
                } catch (SQLException | NamingException ex) {
                    errors.add("Server down. Try again later.");
                    LOG.log(Level.SEVERE, "*** Server Error", ex);
                }
                break;
            }

            case "deleteGame": {
                url = "/Private?action=viewDev&devID=" + myUser.getUserID();

                try {
                    String gameID = request.getParameter("gameID");
                    GameDA.deleteGame(Integer.parseInt(gameID));
                } catch (SQLException | NamingException ex) {
                    errors.add("Server down. Try again later.");
                    LOG.log(Level.SEVERE, "*** Server Error", ex);
                }
                break;
            }

            case "deleteGalleryImage": {
                try {
                    String imageID = request.getParameter("imageID");
                    String gameID = request.getParameter("gameID");

                    if (!GameDA.galleryImageBelongsToGame(Integer.parseInt(imageID), Integer.parseInt(gameID))) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN);
                        return;
                    }

                    GameDA.deleteGalleryImage(Integer.parseInt(imageID));
                    url = "/Developer?action=viewUpdateGallery&gameID=" + gameID;
                } catch (SQLException | NamingException ex) {
                    errors.add("Server down. Try again later.");
                    LOG.log(Level.SEVERE, "*** Server Error", ex);
                }
                break;
            }

            case "addGalleryImages": {
                try {
                    String gameID = request.getParameter("gameID");

                    List<Part> galleryImages = request.getParts()
                            .stream()
                            .filter(part -> part.getName().equals("galleryImages"))
                            .toList();

                    for (Part image : galleryImages) {
                        if (image.getSize() > 0) {
                            byte[] imageBytes = image.getInputStream().readAllBytes();
                            GameDA.insertGalleryImage(Integer.parseInt(gameID), imageBytes);
                        }
                    }
                    url = "/Developer?action=viewUpdateGallery&gameID=" + gameID;
                } catch (SQLException | NamingException ex) {
                    errors.add("Server down. Try again later.");
                    LOG.log(Level.SEVERE, "*** Server Error", ex);
                }
                break;
            }

            case "updateGame": {
                try {
                    int gameID = Integer.parseInt(request.getParameter("gameID"));

                    // Retrieve existing game
                    Game existingGame = GameDA.selectGame(gameID);

                    if (existingGame == null) {
                        errors.add("Game not found.");
                        url = "/Private";
                        break;
                    }

                    // Verify ownership
                    if (existingGame.getUserID() != myUser.getUserID()) {
                        errors.add("You are not authorized to update this game.");
                        url = "/Private";
                        break;
                    }

                    /*
                     * Game Information
                     */
                    String title = request.getParameter("title");
                    String description = request.getParameter("description");

                    BigDecimal price = new BigDecimal(request.getParameter("price"));

                    String releaseDateString = request.getParameter("release_date");

                    LocalDate releaseDate = releaseDateString.isEmpty()
                            ? LocalDate.now()
                            : LocalDate.parse(releaseDateString);

                    boolean released = request.getParameter("released") != null;

                    /*
                     * Cover Art
                     */
                    byte[] coverArt = existingGame.getCoverArt();

                    Part coverArtPart = request.getPart("coverart");

                    if (coverArtPart != null && coverArtPart.getSize() > 0) {
                        coverArt = coverArtPart.getInputStream().readAllBytes();
                    }

                    /*
                     * Game File
                     */
                    String gameFilePath = existingGame.getGameFilePath();

                    Part gameFilePart = request.getPart("game_filepath");

                    if (gameFilePart != null && gameFilePart.getSize() > 0) {
                        gameFilePath = gameFilePart.getSubmittedFileName();
                    }

                    /*
                     * Update Game
                     */
                    GameDA.updateGame(
                            gameID,
                            title,
                            description,
                            price,
                            releaseDate,
                            released,
                            coverArt,
                            gameFilePath
                    );

                    /*
                     * Update Game Tags
                     */
                    LinkedHashMap<Integer, Tag> oldTags
                            = TagDA.selectAllGameTags(gameID);

                    Set<Integer> newTagIDs = new HashSet<>();

                    String[] selectedTags = request.getParameterValues("tags");

                    if (selectedTags != null) {
                        for (String tagID : selectedTags) {
                            newTagIDs.add(Integer.parseInt(tagID));
                        }
                    }

                    // Delete removed tags
                    for (Integer oldTagID : oldTags.keySet()) {
                        if (!newTagIDs.contains(oldTagID)) {
                            TagDA.deleteGameTag(gameID, oldTagID);
                        }
                    }

                    // Insert newly selected tags
                    for (Integer newTagID : newTagIDs) {
                        if (!oldTags.containsKey(newTagID)) {
                            TagDA.insertGameTag(gameID, newTagID);
                        }
                    }

                    request.setAttribute("message", "Game successfully updated!");

                    url = "/Private?action=viewDev&devID=" + myUser.getUserID();

                } catch (SQLException | NamingException ex) {
                    errors.add("Server down. Try again later.");
                    LOG.log(Level.SEVERE, "*** Server Error", ex);

                } catch (NumberFormatException ex) {
                    errors.add("Invalid number entered.");
                    LOG.log(Level.SEVERE, "*** Invalid Number", ex);

                } catch (DateTimeParseException ex) {
                    errors.add("Invalid release date.");
                    LOG.log(Level.SEVERE, "*** Invalid Date", ex);

                } catch (IOException | ServletException ex) {
                    errors.add("There was a problem processing the uploaded files.");
                    LOG.log(Level.SEVERE, "*** File Upload Error", ex);
                }

                break;
            }

            case "postNewGame": {
                try {
                    String title = request.getParameter("title");
                    String description = request.getParameter("description");
                    String priceString = request.getParameter("price");
                    String releaseDateString = request.getParameter("release_date");

                    // Checkbox will be null when unchecked
                    boolean released = request.getParameter("released") != null;

                    BigDecimal price = new BigDecimal(priceString);
                    LocalDate releaseDate = releaseDateString.isEmpty() ? LocalDate.now() : LocalDate.parse(releaseDateString);

                    // Get cover art
                    Part coverArtPart = request.getPart("coverart");
                    byte[] coverArt = null;

                    if (coverArtPart != null && coverArtPart.getSize() > 0) {
                        coverArt = coverArtPart.getInputStream().readAllBytes();
                    }

                    // Get game file
                    Part gameFilePart = request.getPart("game_filepath");

                    String gameFilePath = "";

                    if (gameFilePart != null && gameFilePart.getSize() > 0) {
                        gameFilePath = gameFilePart.getSubmittedFileName();
                    }

                    // Create Game
                    Game game = new Game(
                            myUser.getUserID(),
                            title,
                            description,
                            price,
                            releaseDate,
                            released,
                            coverArt,
                            gameFilePath
                    );

                    // Insert game
                    int generatedID = GameDA.insertGame(game);

                    // Set gameID to id genereated by query
                    game.setGameID(generatedID);

                    /*
                     * Gallery Images
                     */
                    List<Part> galleryImages = request.getParts()
                            .stream()
                            .filter(part -> part.getName().equals("galleryImages"))
                            .toList();

                    for (Part image : galleryImages) {
                        if (image.getSize() > 0) {
                            byte[] imageBytes = image.getInputStream().readAllBytes();
                            GameDA.insertGalleryImage(game.getGameID(), imageBytes);
                        }
                    }

                    /*
                     * Tags
                     */
                    String[] selectedTags = request.getParameterValues("tags");

                    if (selectedTags != null) {
                        for (String tagID : selectedTags) {
                            TagDA.insertGameTag(game.getGameID(), Integer.parseInt(tagID));
                        }
                    }

                    request.setAttribute("message", "Game successfully created!");

                    url = "/Private?action=viewDev&devID=" + myUser.getUserID();

                } catch (SQLException | NamingException ex) {
                    errors.add("Server down. Try again later.");
                    LOG.log(Level.SEVERE, "*** Server Error", ex);

                } catch (NumberFormatException ex) {
                    errors.add("Invalid number entered.");
                    LOG.log(Level.SEVERE, "*** Invalid Number", ex);

                } catch (DateTimeParseException ex) {
                    errors.add("Invalid release date.");
                    LOG.log(Level.SEVERE, "*** Invalid Date", ex);

                }

                break;
            }
        }

        request.setAttribute("errors", errors);

        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
