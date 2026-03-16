package p1;
import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewEmployees")
public class ViewEmployees extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html><html><head>");
        // CRITICAL: Tells the phone NOT to zoom out
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no'>");
        out.println("<title>EMS Dashboard</title>");
        
        out.println("<style>");
        // Global reset to prevent "leaking" elements
        out.println("* { box-sizing: border-box; }");
        out.println("body { font-family: sans-serif; background: #f0f2f5; margin: 0; padding: 0; }");
        
        // Responsive Navbar
        out.println(".navbar { background: #2c3e50; color: white; padding: 15px; display: flex; justify-content: space-between; align-items: center; }");
        
        out.println(".container { padding: 15px; }");
        
        // Search & Add bar (stacks on mobile)
        out.println(".top-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 20px; justify-content: space-between; }");
        out.println(".search-box { display: flex; width: 100%; max-width: 300px; }");
        out.println(".search-box input { flex: 1; padding: 10px; border: 1px solid #ccc; border-radius: 4px 0 0 4px; }");
        out.println(".search-box button { padding: 10px; background: #3498db; color: white; border: none; border-radius: 0 4px 4px 0; }");
        
        // THE FIX FOR YOUR SQUASHED TABLE
        out.println(".table-container { background: white; border-radius: 8px; overflow-x: auto; -webkit-overflow-scrolling: touch; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }");
        out.println("table { width: 100%; border-collapse: collapse; min-width: 700px; }"); // Force minimum width so it doesn't squash
        out.println("th { background: #34495e; color: white; text-align: left; padding: 12px; font-size: 13px; }");
        out.println("td { padding: 12px; border-bottom: 1px solid #eee; font-size: 14px; }");
        
        out.println(".emp-photo { width: 45px; height: 45px; border-radius: 50%; object-fit: cover; }");
        out.println(".btn-add { background: #27ae60; color: white; padding: 10px 15px; text-decoration: none; border-radius: 4px; font-weight: bold; font-size: 14px; }");
        out.println(".action-link { text-decoration: none; font-weight: bold; margin-right: 8px; }");
        out.println("</style></head><body>");

        out.println("<div class='navbar'><strong>EMS Admin</strong><a href='LogoutServlet' style='color:white; text-decoration:none;'>Logout</a></div>");

        out.println("<div class='container'>");
        
        out.println("<div class='top-bar'>");
        out.println("<a href='index.html' class='btn-add'>+ Add New</a>");
        out.println("<form action='SearchEmployee' class='search-box'>");
        out.println("<input type='text' name='query' placeholder='Search...'><button type='submit'>Go</button>");
        out.println("</form></div>");

        // Table with Horizontal Scroll
        out.println("<div class='table-container'><table><thead><tr>");
        out.println("<th>Photo</th><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Salary</th><th>Actions</th>");
        out.println("</tr></thead><tbody>");
        
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:orcl", "testuser", "test123");
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM employees ORDER BY emp_id DESC");
            while (rs.next()) {
                int id = rs.getInt(1);
                out.println("<tr>");
                out.println("<td><img src='GetPhotoServlet?id=" + id + "' class='emp-photo' onerror=\"this.src='https://ui-avatars.com" + rs.getString(2) + "'\"></td>");
                out.println("<td>" + id + "</td>");
                out.println("<td>" + rs.getString(2) + "</td>");
                out.println("<td>" + rs.getString(3) + "</td>");
                out.println("<td>" + rs.getString(4) + "</td>");
                out.println("<td>$" + rs.getDouble(5) + "</td>");
                out.println("<td><a href='EditEmployee?id=" + id + "' class='action-link' style='color:#3498db;'>Edit</a>");
                out.println("<a href='DeleteEmployee?id=" + id + "' class='action-link' style='color:#e74c3c;'>Delete</a></td>");
                out.println("</tr>");
            }
            con.close();
        } catch (Exception e) { out.println("<tr><td colspan='7'>Error: " + e.getMessage() + "</td></tr>"); }

        out.println("</tbody></table></div></div></body></html>");
    }
}
