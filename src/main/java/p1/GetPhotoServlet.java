package p1;

import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

// --- IMPORTANT: Ensure this matches the <img src='GetPhotoServlet?id=...'> in your View page ---
@WebServlet("/GetPhotoServlet")
public class GetPhotoServlet extends HttpServlet {
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		// 1. Get the Employee ID from the URL
		String id = request.getParameter("id");
		
		if (id == null) return;

		try {
			// 2. Database Connection
			Class.forName("oracle.jdbc.driver.OracleDriver");
			Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:orcl", "testuser", "test123");
			
			// 3. Fetch the 'photo' BLOB for this ID
			PreparedStatement ps = con.prepareStatement("SELECT photo FROM employees WHERE emp_id = ?");
			ps.setInt(1, Integer.parseInt(id));
			ResultSet rs = ps.executeQuery();
			
			if (rs.next()) {
				Blob blob = rs.getBlob("photo");
				
				// 4. If a photo exists, stream the bytes to the browser
				if (blob != null && blob.length() > 0) {
					byte[] imgData = blob.getBytes(1, (int) blob.length());
					
					// Set response type so the browser knows it's an image
					response.setContentType("image/jpeg"); 
					
					OutputStream os = response.getOutputStream();
					os.write(imgData);
					os.flush();
					os.close();
				}
			}
			con.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
