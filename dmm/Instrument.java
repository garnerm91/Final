package dmm;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Instrument {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    
    public void openCon(String host, int port) throws IOException {
        socket = new Socket(host, port); // following https://docs.oracle.com/en/java/javase/22/docs/api/java.base/java/net/Socket.html
        socket.setSoTimeout(1000); // 1 sec
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    public void closeCon() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
           //do nothing
        }
    }
    public void sendCommand(String command) {
        out.println(command);
    }
    public String readResponse() throws IOException {
        return in.readLine();
    }
}
// ref https://www.keysight.com/us/en/assets/9925-01339/programming-guides/DM34460-Series-DMM-Programming-Guide.pdf
class keysight extends Instrument {
    public String getIDN() throws IOException {
        sendCommand("*IDN?");
        return readResponse();
    }
    public String MeasVolt() throws IOException {
        sendCommand("MEAS:VOLT?");
        return readResponse();
    }
    public String MeasCurr() throws IOException {
        sendCommand("MEAS:CURR?");
        return readResponse();
    }
    public String MeasRes() throws IOException {
        sendCommand("MEAS:RES?");
        return readResponse();
    }
    public void setVolt(double value) throws IOException {
        sendCommand("SOUR:VOLT " + value);
    }
    public void setCurr(double value) throws IOException {
        sendCommand("SOUR:CURR " + value);
    }
    public void setRes(double value) throws IOException {
        sendCommand("SOUR:RES " + value);
    }
    public Boolean correctDMM(String response) {
        String[] parts = response.split(",");
        if (parts.length > 0 && parts[1].equals("34461A")) { // checks to makesure its right model
            return true;
        } else {
            return false;
        }
    }
    
}