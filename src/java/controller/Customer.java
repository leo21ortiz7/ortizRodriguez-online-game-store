/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import business.Game;
import business.Order;
import business.Payment;
import business.User;
import data.CartDA;
import data.GameDA;
import data.LibraryDA;
import data.UserDA;
import data.WishlistDA;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.function.BiConsumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import util.Checkout;

/**
 *
 * @author leo21
 */
public class Customer extends HttpServlet {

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
            // Verify customer role.
            if (!UserDA.hasRole(myUser.getUserID(), "CUSTOMER")) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

        } catch (SQLException | NamingException ex) {
            LOG.log(Level.SEVERE, "*** Authorization Error", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        if (action == null) {
            action = "viewCustomerHome";
        }

        try {
            switch (action) {
                case "viewCustomerHome": {
                    url = "/customer/customerHome.jsp";
                    break;
                }

                case "viewLibrary": {
                    LinkedHashMap<Integer, Game> libraryGames = LibraryDA.selectLibrary(myUser.getUserID());
                    session.setAttribute("libraryGames", libraryGames);
                    request.setAttribute("showGameStats", false);
                    request.setAttribute("disableTagFiltering", true);
                    url = "/customer/library.jsp";
                    break;
                }

                case "viewWishlist": {
                    LinkedHashMap<Integer, Game> wishlistGames
                            = WishlistDA.selectAllWishlistGames(myUser.getUserID());

                    request.setAttribute("wishlistGames", wishlistGames);

                    // Display wishlist-specific buttons.
                    request.setAttribute("showWishlistRemove", true);
                    request.setAttribute("showAddToCart", true);

                    for (Game game : wishlistGames.values()) {
                        boolean inCart = CartDA.exists(
                                myUser.getUserID(), game.getGameID());

                        request.setAttribute("inCart_" + game.getGameID(), inCart);
                    }

                    // Wishlist tags should not trigger filtering.
                    request.setAttribute("enableTagFiltering", false);

                    url = "/customer/wishlist.jsp";
                    break;
                }

                case "removeFromWishlist": {
                    try {
                        int gameID = Integer.parseInt(request.getParameter("gameID"));

                        WishlistDA.deleteWishlistGame(gameID, myUser.getUserID());

                        request.setAttribute("successMessage", "Game removed from wishlist.");

                    } catch (NumberFormatException ex) {
                        errors.add("Invalid game ID.");

                    } catch (SQLException | NamingException ex) {
                        LOG.log(Level.SEVERE, "Error removing game from wishlist.", ex);
                        errors.add("Unable to remove game from wishlist.");
                    }

                    // Refresh wishlist after removal.
                    LinkedHashMap<Integer, Game> wishlistGames
                            = WishlistDA.selectAllWishlistGames(myUser.getUserID());

                    request.setAttribute("wishlistGames", wishlistGames);
                    request.setAttribute("showWishlistRemove", true);
                    request.setAttribute("showAddToCart", true);
                    request.setAttribute("enableTagFiltering", false);

                    url = "/customer/wishlist.jsp";
                    break;
                }

                case "viewCart": {
                    LinkedHashMap<Integer, Game> cartGames = CartDA.selectUserCartGames(myUser.getUserID());

                    LinkedHashMap<Integer, Game> libraryGames = LibraryDA.selectLibrary(myUser.getUserID());
                    cartGames.keySet().removeIf(key -> libraryGames.containsKey(key));

                    BigDecimal totalPrice = BigDecimal.ZERO;

                    for (Game game : cartGames.values()) {
                        totalPrice = totalPrice.add(game.getGamePrice());
                    }

                    session.setAttribute("cartGames", cartGames);
                    session.setAttribute("totalPrice", totalPrice);
                    url = "/customer/cart.jsp";
                    break;
                }

                case "removeFromCart": {
                    String gameID = request.getParameter("gameID");
                    CartDA.deleteCartGame(Integer.parseInt(gameID), myUser.getUserID());
                    url = "/Customer?action=viewCart";
                    break;
                }

                case "addToCartAsync": {
                    String gameID = request.getParameter("gameID");

                    if (gameID == null || gameID.isBlank()) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "Missing gameID parameter.");
                        return;
                    }

                    try {
                        int id = Integer.parseInt(gameID);

                        CartDA.insertCartGame(myUser.getUserID(), id);

                        response.setContentType("text/plain;charset=UTF-8");
                        response.getWriter().write("Game added to cart!");
                        return;

                    } catch (NumberFormatException ex) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "Invalid gameID parameter.");
                        return;
                    }
                }

                case "addToWishlistAsync": {
                    String gameID = request.getParameter("gameID");

                    if (gameID == null || gameID.isBlank()) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "Missing gameID parameter.");
                        return;
                    }

                    try {
                        int id = Integer.parseInt(gameID);

                        WishlistDA.insertWishlistGame(myUser.getUserID(), id);

                        response.setContentType("text/plain;charset=UTF-8");
                        response.getWriter().write("Game added to wishlist!");
                        return;

                    } catch (NumberFormatException ex) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "Invalid gameID parameter.");
                        return;
                    }
                }

                case "removeFromCartAsync": {
                    String gameID = request.getParameter("gameID");

                    if (gameID == null || gameID.isBlank()) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "Missing gameID parameter.");
                        return;
                    }

                    try {
                        int id = Integer.parseInt(gameID);

                        int rows = CartDA.deleteCartGame(id, myUser.getUserID());

                        response.setContentType("text/plain;charset=UTF-8");

                        if (rows > 0) {
                            response.getWriter().write("Game removed from cart!");
                        } else {
                            response.getWriter().write("Game was not found in your cart.");
                        }

                        return;

                    } catch (NumberFormatException ex) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "Invalid gameID parameter.");
                        return;
                    }
                }

                case "removeFromWishlistAsync": {
                    String gameID = request.getParameter("gameID");

                    if (gameID == null || gameID.isBlank()) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "Missing gameID parameter.");
                        return;
                    }

                    try {
                        int id = Integer.parseInt(gameID);

                        int rows = WishlistDA.deleteWishlistGame(id, myUser.getUserID());

                        response.setContentType("text/plain;charset=UTF-8");

                        if (rows > 0) {
                            response.getWriter().write("Game removed from wishlist!");
                        } else {
                            response.getWriter().write("Game was not found in your wishlist.");
                        }

                        return;

                    } catch (NumberFormatException ex) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "Invalid gameID parameter.");
                        return;
                    }
                }

                // HANDLE CHECKOUT
                case "checkoutGame": {
                    String gameID = request.getParameter("gameID");
                    Game game = GameDA.selectGame(Integer.parseInt(gameID));

                    LinkedHashMap<Integer, Game> checkoutGames = new LinkedHashMap();
                    checkoutGames.put(game.getGameID(), game);

                    request.setAttribute("showTags", false);
                    session.setAttribute("checkoutGames", checkoutGames);
                    session.setAttribute("totalPrice", game.getGamePrice());
                    url = "/customer/checkout.jsp";
                    break;
                }

                case "checkoutCart": {
                    LinkedHashMap<Integer, Game> checkoutGames = CartDA.selectUserCartGames(myUser.getUserID());

                    LinkedHashMap<Integer, Game> libraryGames = LibraryDA.selectLibrary(myUser.getUserID());
                    checkoutGames.keySet().removeIf(key -> libraryGames.containsKey(key));

                    request.setAttribute("showTags", false);
                    session.setAttribute("checkoutGames", checkoutGames);
                    url = "/customer/checkout.jsp";
                    break;
                }

                case "completePurchase": {
                    Order order = new Order();
                    order.setUserID(myUser.getUserID());
                    order.setOrderDate(LocalDateTime.now());
                    Payment payment = new Payment();
                    payment.setPaymentDate(LocalDateTime.now());

                    LinkedHashMap<Integer, Game> purchaseGames
                            = (LinkedHashMap<Integer, Game>) session.getAttribute("checkoutGames");

                    int orderID = Checkout.checkout(order, payment, purchaseGames);
                    int itemCount = purchaseGames.size();

                    request.setAttribute("orderID", orderID);
                    request.setAttribute("itemCount", itemCount);
                    url = "/customer/receipt.jsp";
                }

            }
        } catch (SQLException | NamingException ex) {
            errors.add("Server down. Try again later.");
            LOG.log(Level.SEVERE, "*** Server Error", ex);
        } catch (Error ex) {
            LOG.log(Level.SEVERE, null, ex);
        }

        request.setAttribute("controller", "Customer");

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
