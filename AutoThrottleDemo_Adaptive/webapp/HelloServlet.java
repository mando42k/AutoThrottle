import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/plain");

        try {
            // Random delay between 0 and 2 seconds
            int delay = (int) (Math.random() * 3);
            URL url = new URL("https://httpbin.org/delay/" + delay);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder responseText = new StringBuilder();
            String inputLine;

            while ((inputLine = in.readLine()) != null) {
                responseText.append(inputLine);
            }
            in.close();

            resp.getWriter().println("Hello from AutoThrottle!");
            resp.getWriter().println("Simulated delay: " + delay + "s");
            resp.getWriter().println("Upstream response: " + responseText.substring(0, Math.min(100, responseText.length())) + "...");
        } catch (Exception e) {
            resp.getWriter().println("Failed to call delay API: " + e.getMessage());
        }
    }
}
