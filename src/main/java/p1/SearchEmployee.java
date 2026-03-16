package p1;

import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/SearchEmployee")
public class SearchEmployee extends HttpServlet {
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		// 1. Get the text entered in the search bar
		String query = request.getParameter("query");
		
		response.setContentType("text/html");
		PrintWriter out = response.getWriter();
		
		// 2. Styling (matching your ViewEmployees page)
		out.println("<html><head><style>body{font-family:sans-serif; background:#f4f7f6; padding:50px;} "
				+ "table{width:100%; border-collapse:collapse; background:white;} "
				+ "th,td{padding:12px; border:1px solid #ddd; text-align:left;} "
				+ "th{background:#007bff; color:white;}</style></head><body>");

		out.println("<h2>Search Results for: '" + (query != null ? query : "") + "'</h2>");
		out.println("<table border='1'><tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Salary</th><th>Actions</th></tr>");

		try {
			// 3. Connect to your Oracle database
			Class.forName("oracle.jdbc.driver.OracleDriver");
			Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:orcl", "testuser", "test123");

			// 4. Use 'LIKE' with '%' for partial name matching (case-insensitive)
			String sql = "SELECT * FROM employees WHERE LOWER(name) LIKE ? ORDER BY emp_id DESC";
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1, "%" + query.toLowerCase() + "%");
			
			ResultSet rs = ps.executeQuery();

			// 5. Display the matching employees
			boolean found = false;
			while (rs.next()) {
				found = true;
				int id = rs.getInt(1);
				out.println("<tr>" +
						"<td>" + id + "</td>" +
						"<td>" + rs.getString(2) + "</td>" +
						"<td>" + rs.getString(3) + "</td>" +
						"<td>" + rs.getString(4) + "</td>" +
						"<td>" + rs.getDouble(5) + "</td>" +
						"<td>" +
						"<a href='EditEmployee?id=" + id + "' style='color:blue;'>Edit</a> | " +
						"<a href='DeleteEmployee?id=" + id + "' style='color:red;'>Delete</a>" +
						"</td>" +
						"</tr>");
			}

			if (!found) {
				out.println("<tr><td colspan='6' style='text-align:center;'>No employees found matching that name.</td></tr>");
			}

			con.close();
		} catch (Exception e) {
			out.println("Error: " + e.getMessage());
		}

		out.println("</table><br><a href='ViewEmployees'>Back to Full List</a></body></html>");
	}
}
