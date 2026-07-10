package com.socket;

import com.ClientsHandler;

import javax.net.ssl.SSLException;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Server {
    public static final int PORT_NUMBER = 65483;

    public static void main(String[] args) {
        try {
            System.setProperty("javax.net.ssl.keyStore","chatroom.store");
            System.setProperty("javax.net.ssl.keyStorePassword","123456789");
            ServerSocket serverSocket = SSLServerSocketFactory.getDefault().createServerSocket(PORT_NUMBER);

            while(!serverSocket.isClosed()) {
                new Thread(new ClientsHandler(serverSocket.accept()))
                        .start();
            }

        }catch (SSLException e) {
            System.out.println("Server reset ....");
        } catch (IOException e) {
            System.out.println("Server reset ....");
        }
    }
    private static void testReceive(ServerSocket serverSocket,Socket socket)  {
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            dis.readUTF();

            String fileName = dis.readUTF();
            long fileSizeAsBytes = dis.readLong();


            int n = 0;
            byte[]buf = new byte[4092];
            //create a new fileoutputstream for each new file
            FileOutputStream fos = new FileOutputStream("downloaded/downloaded_images/ffff3.jpg");
            //read file
            while((n = dis.read(buf)) != -1 && n != 3){
                fos.write(buf,0,n);
                fos.flush();
            }
            fos.close();

        } catch (IOException e) {
            e.printStackTrace();
            try {
                serverSocket.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

    }


}