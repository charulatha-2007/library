package libraryservlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;


 
@WebServlet("/library")
public class library extends HttpServlet {
	Connection con;

    // init()
    public void init() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/librarydb",
                "root",
                "root"
            );
            System.out.println("DB CONNECTED");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // service()
    public void service(ServletRequest request, ServletResponse response)
            throws IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");

        try {
            if ("add".equals(action)) {

                String title = request.getParameter("title");
                String author = request.getParameter("author");
                double price = Double.parseDouble(
                        request.getParameter("price"));

                PreparedStatement ps =
                        con.prepareStatement(
                                "INSERT INTO books(title,author,price) VALUES (?,?,?)");

                ps.setString(1, title);
                ps.setString(2, author);
                ps.setDouble(3, price);

                ps.executeUpdate();

                out.println("<h2>Book Added Successfully</h2>");
                out.println("<a href='addbook.html'>Add Another</a>");

            } else if ("view".equals(action)) {

                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM books");

                out.println("<h2>Book List</h2>");
                out.println("<table border='1'>");
                out.println("<tr><th>ID</th><th>Title</th><th>Author</th><th>Price</th></tr>");

                while (rs.next()) {
                    out.println("<tr>");
                    out.println("<td>" + rs.getInt("id") + "</td>");
                    out.println("<td>" + rs.getString("title") + "</td>");
                    out.println("<td>" + rs.getString("author") + "</td>");
                    out.println("<td>" + rs.getDouble("price") + "</td>");
                    out.println("</tr>");
                }

                out.println("</table>");
                out.println("<br><a href='addbook.html'>Back</a>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error Occurred</h3>");
            out.println(e);
        }
    }

    // destroy()
    public void destroy() {
        try {
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}