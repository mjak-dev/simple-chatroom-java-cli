package com;

import com.enums.ItemChosen;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.List;

public class ClientsHandler implements Runnable {

    private static List<ClientsHandler> clients = new LinkedList<>();

    private Socket socket;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;
    private String userName;

    //initialize variables
    public ClientsHandler(Socket socket) {
        this.socket = socket;
        try {
            dataInputStream = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            dataOutputStream = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));

            userName = dataInputStream.readUTF(); //get userName while userName sent from Client class

            clients.add(this);
            broadcastMessage(String.format("%s joined the chat ",userName));
            System.out.println("new Client connected");
        } catch (IOException e) {
            closeEveryThing();
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        while(!socket.isClosed()) {
            try {
                ItemChosen itemChosen = ItemChosen.valueOf(dataInputStream.readUTF());
                if (itemChosen == ItemChosen.TEXT_MESSAGE) {
                    String msg = dataInputStream.readUTF();
                    broadcastMessage(msg);
                }
                if (itemChosen == ItemChosen.IMAGE) {

                    String userSent = dataInputStream.readUTF();
                    String fileName = dataInputStream.readUTF();
                    long fileSizeAsBytes = dataInputStream.readLong();

                    File receivedImage = new File(String.format("downloaded/downloaded_images/%s",fileName));

                    int n = 0;
                    byte[]buf = new byte[4092];
                    //create a new fileoutputstream for each new file
                    FileOutputStream fos = new FileOutputStream(receivedImage);
                    //read file
                    while((n = dataInputStream.read(buf)) != -1 && n != 3){
                        fos.write(buf,0,n);
                        fos.flush();
                    }
                    System.out.println("image downloading completed !");

                    fos.close();

                    broadcastImage(receivedImage);
                    }
                if (itemChosen == ItemChosen.VOICE) {
                    String senderUser = dataInputStream.readUTF();

                    String fileName = dataInputStream.readUTF();
                    long fileSizeAsBytes = dataInputStream.readLong();

                    File receivedVoice = new File(String.format("downloaded/downloaded_voices/%s",fileName));

                    int n = 0;
                    byte[]buf = new byte[4092];

                    System.out.println(senderUser+":\treceiving voice...\t "+fileName+" with size:"+(fileSizeAsBytes/1024)+" KB");

                    FileOutputStream fos = new FileOutputStream(receivedVoice);
                    //read file
                    int len = 0;
                    while((n = dataInputStream.read(buf)) != -1 && n != 3){
                        fos.write(buf,0,n);
                        fos.flush();
                    }
                    fos.close();
                    System.out.println(senderUser+":\tvoice downloading completed !!");

                    broadcastVoice(receivedVoice);
                }


            } catch (IOException e) {
                closeEveryThing();
                e.printStackTrace();


            }
        }
    }

    private void broadcastMessage(String message) {
        for (ClientsHandler client:clients) {
            if (!client.userName.equals(userName)) {
                new Sender(client.dataOutputStream,o -> {
                    closeEveryThing();
                    return null;
                }).sendTextMessage(message);
            }

        }
    }

    private void broadcastImage(File receivedImage) {
        for (ClientsHandler clientsHandler:clients) {
            if (!clientsHandler.userName.equals(userName)) {
                new Sender(clientsHandler.dataOutputStream,o -> {
                    closeEveryThing();
                    return null;
                }).sendImage(userName,receivedImage);
            }

        }
    }

    private void broadcastVoice(File receivedVoice) {
        for (ClientsHandler clientsHandler:clients) {
            if (!clientsHandler.userName.equals(userName)) {
                new Sender(clientsHandler.dataOutputStream,o -> {
                    closeEveryThing();
                    return null;
                }).sendVoice(receivedVoice,userName);
            }
        }
    }

    private void closeEveryThing() {
        try {
            if (socket != null)
                socket.close();
            if (dataInputStream != null)
                dataInputStream.close();
            if (dataOutputStream != null)
                dataOutputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        clients.remove(this);
        broadcastMessage("Client left the chat ");
    }
}
