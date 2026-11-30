/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import business.Game;
import business.Order;
import business.Role;
import business.Tag;
import business.User;
import data.CartDA;
import data.GameDA;
import data.LibraryDA;
import data.OrderDA;
import data.TagDA;
import data.UserDA;
import data.WishlistDA;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import util.GameSearch;

/**
 *
 * @author leo21
 */
public class Private extends HttpServlet {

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
        LinkedHashMap<String, Role> userRoles = (LinkedHashMap<String, Role>) session.getAttribute("userRoles");

        ArrayList errors = new ArrayList();

        // Verify that the user is logged in.
        if (myUser == null) {
            response.sendRedirect(request.getContextPath()
                    + "/Public?action=viewLogin");
            return;
        }

        try {
            // Verify customer role.
            if (!UserDA.hasRole(myUser.getUserID(), "CUSTOMER")
                    && !UserDA.hasRole(myUser.getUserID(), "DEVELOPER")) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

        } catch (SQLException | NamingException ex) {
            LOG.log(Level.SEVERE, "*** Authorization Error", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        if (action == null) {
            action = "viewLogin";
        }

        try {
            switch (action) {
                case "viewGame": {
                    url = "/private/game.jsp";

                    Game game = GameDA.selectGame(Integer.parseInt(request.getParameter("gameID")));

                    if (userRoles.containsKey("CUSTOMER")) {
                        // Check status of user to game
                        boolean ownsGame = LibraryDA.ownsGame(myUser.getUserID(), game.getGameID());
                        boolean isWishlisted = WishlistDA.exists(myUser.getUserID(), game.getGameID());
                        boolean isCarted = CartDA.exists(myUser.getUserID(), game.getGameID());

                        request.setAttribute("ownsGame", ownsGame);
                        request.setAttribute("isWishlisted", isWishlisted);
                        request.setAttribute("isCarted", isCarted);
                    }

                    if (userRoles.containsKey("DEVELOPER")) {
                        boolean isGameCreator = myUser.isGameCreator(game.getUserID());
                        request.setAttribute("isGameCreator", isGameCreator);
                    }

                    request.setAttribute("game", game);
                    request.setAttribute("userRoles", userRoles);
                    break;
                }

                case "viewDev": {
                    url = "/private/developerProfile.jsp";

                    int devID = Integer.parseInt(request.getParameter("devID"));

                    User user = UserDA.selectUser(devID);

                    if (user == null || !UserDA.hasRole(devID, "DEVELOPER")) {
                        errors.add("Developer not found.");
                        url = "/Public?action=viewCatalog";
                        break;
                    }

                    LinkedHashMap<Integer, Game> devGames
                            = GameDA.selectGamesByUserID(user.getUserID());

                    int devWishlists = 0;
                    int devOrders = 0;
                    int devPreorders = 0;

                    for (Game game : devGames.values()) {

                        devWishlists += game.getWishlistCount();

                        if (game.isReleased()) {
                            devOrders += game.getOrderCount();
                        } else {
                            devPreorders += game.getOrderCount();
                        }
                    }

                    session.setAttribute("developer", user);
                    session.setAttribute("devList", devGames);
                    session.setAttribute("gameList", devGames);
                    session.setAttribute("gameTerm", "");
                    session.setAttribute("devTerm", user.getUsername());
                    request.setAttribute("devWishlists", devWishlists);
                    request.setAttribute("devOrders", devOrders);
                    request.setAttribute("devPreorders", devPreorders);

                    break;
                }

                case "search": {
                    url = "/private/developerProfile.jsp";

                    User dev = (User) session.getAttribute("developer");
                    LinkedHashMap<Integer, Game> devList = (LinkedHashMap<Integer, Game>) session.getAttribute("devList");

                    String gameTerm = request.getParameter("gameTerm");
                    String devTerm = request.getParameter("devTerm");

                    LinkedHashMap<Integer, Game> searchedList = GameSearch.search(devList, gameTerm, devTerm);
                    searchedList.values().removeIf(game -> game.getUserID() != dev.getUserID());

                    session.setAttribute("gameTerm", gameTerm);
                    session.setAttribute("devTerm", devTerm);
                    //session.setAttribute("devList", searchedList);
                    session.setAttribute("gameList", searchedList);

                    break;
                }

                case "singleTagFilter": {
                    url = "/private/developerProfile.jsp";

                    LinkedHashMap<Integer, Game> devList = new LinkedHashMap<>();
                    devList = (LinkedHashMap<Integer, Game>) session.getAttribute("devList");

                    // Filter method takes list of tags
                    LinkedHashMap<Integer, Tag> tagFilterList = new LinkedHashMap<>();
                    Tag tag = TagDA.selectTag(Integer.parseInt(request.getParameter("tagID")));
                    tagFilterList.put(tag.getTagID(), tag);

                    LinkedHashMap<Integer, Game> searchedList = GameSearch.tagFilterExclusive(devList, tagFilterList);

                    //session.setAttribute("devList", searchedList);
                    session.setAttribute("gameList", searchedList);

                    break;
                }

                case "multiTagFilter": {
                    url = "/private/developerProfile.jsp";

                    LinkedHashMap<Integer, Game> devList = new LinkedHashMap();
                    LinkedHashMap<Integer, Game> filteredList = new LinkedHashMap<>();
                    LinkedHashMap<Integer, Tag> tagFilterList = new LinkedHashMap<>();

                    devList = (LinkedHashMap<Integer, Game>) session.getAttribute("devList");

                    String[] selectedTags = request.getParameterValues("tags");

                    String restriction = request.getParameter("filterRestriction");

                    if (selectedTags == null || selectedTags.length == 0) {
                        filteredList = (LinkedHashMap<Integer, Game>) session.getAttribute("devList");
                    } else {
                        for (String tagID : selectedTags) {
                            Tag tag = TagDA.selectTag(Integer.parseInt(tagID));
                            tagFilterList.put(tag.getTagID(), tag);
                        }

                        if (restriction == null || restriction.equals("inclusive")) {
                            filteredList = GameSearch.tagFilterInclusive(devList, tagFilterList);
                        } else {
                            filteredList = GameSearch.tagFilterExclusive(devList, tagFilterList);
                        }
                    }

                    session.setAttribute("gameList", filteredList);
                    break;
                }

            }
        } catch (SQLException | NamingException ex) {
            errors.add("Server down. Try again later.");
            LOG.log(Level.SEVERE, "*** Server Error", ex);
        } catch (Error ex) {
            LOG.log(Level.SEVERE, null, ex);
        }

        request.setAttribute("controller", "Private");
        request.setAttribute("hideDevTerm", true);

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
