/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import business.Game;
import business.Role;
import business.Tag;
import business.User;
import data.GameDA;
import data.TagDA;
import data.TransactionDA;
import data.UserDA;
import java.io.IOException;
import java.io.PrintWriter;
import java.security.NoSuchAlgorithmException;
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
import org.apache.catalina.realm.SecretKeyCredentialHandler;
import util.GameSearch;

/**
 *
 * @author leo21
 */
public class Public extends HttpServlet {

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

        ArrayList errors = new ArrayList();

        if (action == null) {
            action = "viewLogin";
        }

        try {
            switch (action) {
                case "viewLogin": {
                    session.invalidate();
                    url = "/login.jsp";
                    break;
                }

                case "viewRegister": {
                    url = "/register.jsp";
                    break;
                }

                case "viewCatalog": {
                    LinkedHashMap<Integer, Game> catalog = new LinkedHashMap();
                    catalog = (LinkedHashMap<Integer, Game>) session.getAttribute("catalog");
                    if (catalog.isEmpty()) {
                        catalog = GameDA.selectAllGames();
                    }
                    session.setAttribute("gameList", catalog);
                    session.setAttribute("tags", TagDA.selectAllTags());
                    session.setAttribute("gameTerm", "");
                    session.setAttribute("devTerm", "");

                    url = "/catalog.jsp";
                    break;
                }

                case "login": {
                    url = "/login.jsp";

                    String username = request.getParameter("username");
                    String password = request.getParameter("password");

                    User user = UserDA.selectUserByUsername(username);

                    // Initialize credential handler
                    SecretKeyCredentialHandler chv;
                    try {
                        chv = new SecretKeyCredentialHandler();
                        chv.setAlgorithm("PBKDF2WithHmacSHA256");
                        chv.setKeyLength(256);
                        chv.setSaltLength(16);
                        chv.setIterations(4096);

                        if (user == null || !chv.matches(password, user.getPassword())) {
                            //if (user == null || !password.equals(user.getPassword())) {
                            request.setAttribute("message", "invalid credentials");
                        } else {
                            request.changeSessionId();
                            LinkedHashMap<String, Role> userRoles = UserDA.selectUserRoles(user.getUserID());
                            session.setAttribute("myUser", user);
                            session.setAttribute("userRoles", userRoles);
                            session.setAttribute("catalog", GameDA.selectAllGames());
                            request.setAttribute("message", "Successfull Login!");

                            url = "/Public?action=viewCatalog";

                        }
                    } catch (NoSuchAlgorithmException ex) {
                        Logger.getLogger(Public.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    
                    break;
                }

                case "register": {
                    url = "/register.jsp";

                    String username = request.getParameter("username");
                    String email = request.getParameter("email");
                    String password = request.getParameter("password");
                    String role = request.getParameter("role");

                    // Validate username
                    int usernameErrors = 0;

                    if (username == null || username.trim().isEmpty()) {
                        errors.add("Username is required.");
                        usernameErrors++;
                    } else {
                        username = username.trim();

                        if (username.length() < 4 || username.length() > 20) {
                            errors.add("Username must be between 4-20 characters inclusive.");
                            usernameErrors++;
                        }

                        if (UserDA.selectUserByUsername(username) != null) {
                            errors.add("Username is already in the database.");
                            usernameErrors++;
                        }
                    }

                    if (usernameErrors == 0) {
                        request.setAttribute("username", username);
                    }

                    // Validate email
                    ArrayList<String> emailErrors = User.validateEmail(email);

                    errors.addAll(emailErrors);

                    if (emailErrors.isEmpty()) {
                        email = email.trim();

                        if (UserDA.selectUserByEmail(email) != null) {
                            errors.add("Email is already in the database.");
                        } else {
                            request.setAttribute("email", email);
                        }
                    }

                    // Validate password
                    ArrayList<String> passwordErrors = User.validatePassword(password);

                    errors.addAll(passwordErrors);

                    // Validate role
                    if (role == null
                            || (!role.equals("DEVELOPER") && !role.equals("CUSTOMER"))) {
                        errors.add("Please select a valid account type.");
                    } else {
                        request.setAttribute("role", role);
                    }

                    // Register user if there are no validation errors
                    if (errors.isEmpty()) {
                        try {
                            SecretKeyCredentialHandler ch = new SecretKeyCredentialHandler();
                            ch.setAlgorithm("PBKDF2WithHmacSHA256");
                            ch.setKeyLength(256);
                            ch.setSaltLength(16);
                            ch.setIterations(4096);

                            String hash = ch.mutate(password);

                            User user = new User(username, email, hash);

                            int userID = TransactionDA.transaction(connection -> {

                                int generatedID = UserDA.insertUser(connection, user);

                                if (generatedID <= 0) {
                                    throw new SQLException("Unable to retrieve generated user ID.");
                                }

                                Role userRole = new Role(generatedID, role);

                                int roleRows = UserDA.insertRole(connection, userRole);

                                if (roleRows != 1) {
                                    throw new SQLException("Unable to assign role to user.");
                                }
                                return generatedID;
                            });

                            if (userID > 0) {
                                url = "/login.jsp";
                            } else {
                                errors.add("Unable to register user. Please try again.");
                            }

                        } catch (Exception ex) {
                            LOG.log(Level.SEVERE, null, ex);
                            errors.add("An error occurred while creating your account.");
                        }
                    }

                    if (!errors.isEmpty()) {
                        request.setAttribute("errors", errors);
                    }

                    break;
                }

                case "search": {
                    url = "/catalog.jsp";

                    LinkedHashMap<Integer, Game> catalog = new LinkedHashMap<>();
                    catalog = (LinkedHashMap<Integer, Game>) session.getAttribute("catalog");

                    String gameTerm = request.getParameter("gameTerm");
                    String devTerm = request.getParameter("devTerm");

                    LinkedHashMap<Integer, Game> searchedCatalog = GameSearch.search(catalog, gameTerm, devTerm);

                    session.setAttribute("gameTerm", gameTerm);
                    session.setAttribute("devTerm", devTerm);
                    //session.setAttribute("catalog", searchedCatalog);
                    session.setAttribute("gameList", searchedCatalog);

                    break;
                }

                case "singleTagFilter": {
                    url = "/catalog.jsp";

                    LinkedHashMap<Integer, Game> catalog = new LinkedHashMap<>();
                    catalog = (LinkedHashMap<Integer, Game>) session.getAttribute("catalog");

                    // Filter method takes list of tags
                    LinkedHashMap<Integer, Tag> tagFilterList = new LinkedHashMap<>();
                    Tag tag = TagDA.selectTag(Integer.parseInt(request.getParameter("tagID")));
                    tagFilterList.put(tag.getTagID(), tag);

                    LinkedHashMap<Integer, Game> searchedCatalog = GameSearch.tagFilterExclusive(catalog, tagFilterList);

                    //session.setAttribute("catalog", searchedCatalog);
                    session.setAttribute("gameList", searchedCatalog);

                    break;
                }

                case "multiTagFilter": {
                    url = "/catalog.jsp";

                    LinkedHashMap<Integer, Game> catalog = new LinkedHashMap();
                    LinkedHashMap<Integer, Game> filteredCatalog = new LinkedHashMap<>();
                    LinkedHashMap<Integer, Tag> tagFilterList = new LinkedHashMap<>();

                    catalog = (LinkedHashMap<Integer, Game>) session.getAttribute("catalog");

                    String[] selectedTags = request.getParameterValues("tags");

                    String restriction = request.getParameter("filterRestriction");

                    if (selectedTags != null) {
                        for (String tagID : selectedTags) {
                            Tag tag = TagDA.selectTag(Integer.parseInt(tagID));
                            tagFilterList.put(tag.getTagID(), tag);
                        }

                        if (restriction == null || restriction.equals("inclusive")) {
                            filteredCatalog = GameSearch.tagFilterInclusive(catalog, tagFilterList);
                        } else {
                            filteredCatalog = GameSearch.tagFilterExclusive(catalog, tagFilterList);
                        }

                        session.setAttribute("gameList", filteredCatalog);
                    }

                    break;
                }

            }
        } catch (SQLException | NamingException ex) {
            errors.add("Server down. Try again later.");
            LOG.log(Level.SEVERE, "*** Server Error", ex);
        }

        request.setAttribute("controller", "Public");
        request.setAttribute("hideDevTerm", false);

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
