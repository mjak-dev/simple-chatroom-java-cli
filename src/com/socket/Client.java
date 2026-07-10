package com.socket;

import com.Sender;
import com.enums.ItemChosen;

import javax.net.ssl.SSLSocketFactory;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class Client {
    private Socket socket;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;
    private String userName;

    private Scanner scanner;

    public static void main(String[] args) throws IOException {

        Client client = null;
        try {
            client = new Client();
            System.setProperty("javax.net.ssl.trustStore","chatroom.store");
            System.setProperty("javax.net.ssl.trustStorePassword","123456789");
            client.socket = SSLSocketFactory.getDefault().createSocket("localhost", Server.PORT_NUMBER);
            client.dataInputStream = new DataInputStream(client.socket.getInputStream());
            client.dataOutputStream = new DataOutputStream(client.socket.getOutputStream());
            client.scanner = new Scanner(System.in);

          client.listenMessages();
          client.sendMessage();

//            Client finalClient = client;
//            new Sender(new DataOutputStream(new BufferedOutputStream(client.socket.getOutputStream())), o -> {
//                finalClient.closeEveryThing();
//                return null;
//            }).sendImage(new File("files/images/img2.jpg"));

        } catch (IOException e) {
            e.printStackTrace();
            client.closeEveryThing();
        }
    }


    private void listenMessages() {
        new Thread(() -> {
            while (!socket.isClosed()) {
                try {
                    ItemChosen itemChosen = ItemChosen.valueOf(dataInputStream.readUTF());

                    if (itemChosen == ItemChosen.TEXT_MESSAGE) {
                        String messageFromOtherClients = dataInputStream.readUTF();
                        System.out.println(messageFromOtherClients);
                    }

                    if (itemChosen == ItemChosen.IMAGE) {

                        String userSent = dataInputStream.readUTF();

                        String fileName = dataInputStream.readUTF();
                        long fileSizeAsBytes = dataInputStream.readLong();

                        int n = 0;
                        byte[]buf = new byte[4092];

                        System.out.println(userSent+":\treceiving image "+fileName+" with size:"+(fileSizeAsBytes/1_048_576)+" MB ...");
                        //read file
                        int len = 0;
                        while((n = dataInputStream.read(buf)) != -1 && n != 3){
                            len += n;
                        }
                        System.out.println(userSent+":\timage downloading completed !");


                    }

                    if (itemChosen == ItemChosen.VOICE) {
                        String senderUser = dataInputStream.readUTF();

                        String voiceName = dataInputStream.readUTF();
                        long fileSizeAsBytes = dataInputStream.readLong();

                        int n = 0;
                        byte[]buf = new byte[4092];

                        System.out.println(senderUser+":\treceiving voice...\t "+voiceName+" with size:"+(fileSizeAsBytes/1024)+" KB");
                        //read file
                        int len = 0;
                        while((n = dataInputStream.read(buf)) != -1 && n != 3){
                            len += n;
                        }
                        System.out.println(String.format(senderUser+":\tvoice downloading completed with %s MB !!\n",len));


                    }

                } catch (IOException e) {
                    e.printStackTrace();
                    closeEveryThing();
                }
            }
        }).start();
    }

    private void sendMessage() {
        try {
            System.out.println("enter your userName : ");
            userName = scanner.nextLine();

            dataOutputStream.writeUTF(userName);
            dataOutputStream.flush();

            Sender sender = new Sender(dataOutputStream, o -> {
                closeEveryThing();
                return null;
            });
            while(!socket.isClosed()) {
                //ask from user that witch one want to send: image,text,voice
                ItemChosen itemChosen = getItemChosenForSending();

                if (itemChosen == ItemChosen.TEXT_MESSAGE) {
                    System.out.println("enter message value:");
                    String message = scanner.nextLine();
                    message = scanner.nextLine();
                    sender.sendTextMessage(String.format("%s: %s", userName, message));
                } else if (itemChosen == ItemChosen.IMAGE) {
                    ArrayList<File> images = new ArrayList<>();
                    int i =1;
                    File imageFile = new File(String.format("files/images/img%s.jpg",i));
                    while(imageFile.exists()) {
                        i++;

                        images.add(imageFile);
                        imageFile = new File(String.format("files/images/img%s.jpg",i));
                    }
                    int imageNo = getImageNo(images);
                    sender.sendImage(userName,images.get(imageNo-1));

                } else if (itemChosen == ItemChosen.VOICE) {
                    List<File> voices = new LinkedList<>();
                    int i =1;
                    File voiceFile = new File(String.format("files/voices/voice%s.mp3",i));
                    while(voiceFile.exists()) {
                        i++;

                        voices.add(voiceFile);
                        voiceFile = new File(String.format("files/voices/voice%s.mp3",i));
                    }
                    int voiceNo = getVoiceNo(voices);
                    sender.sendVoice(voices.get(voiceNo-1),userName);
                }


            }
        } catch (IOException e) {
            e.printStackTrace();
            closeEveryThing();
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

    }

    private ItemChosen getItemChosenForSending() {
        String itemNo = "";
        do {
            System.out.println("witch one to you want to send ? \n(1.text\n2.image\n3.voice)");
            itemNo = scanner.next();

        }while(!itemNo.matches("[123]*") && itemNo.length() > 1);

        ItemChosen itemChosen = null;

        switch (itemNo){
            case "1":
                itemChosen = ItemChosen.TEXT_MESSAGE;
                break;
            case "2":
                itemChosen = ItemChosen.IMAGE;
                break;
            case "3":
                itemChosen = ItemChosen.VOICE;
                break;
        }

        return itemChosen;
    }

    private int getImageNo(ArrayList<File> images) {
        String message = "";
        for (int i = 1; i <= images.size(); i++) {
            message += String.format("%s.%s\n",i,images.get(i-1).getName());
        }

        String regex = "[";
        for (int i = 0; i <images.size() ; i++) {
            regex += i+1;
        }
        regex += "]*";

        System.out.format("enter %s\n",message);
        String itemNo = "";
        do {
            itemNo = scanner.next();
        }while (!itemNo.matches(regex));

        return Integer.parseInt(itemNo);
    }

    private int getVoiceNo(List<File> voices) {
        String message = "";
        for (int i = 1; i <= voices.size(); i++) {
            message += String.format("%s.%s\n",i,voices.get(i-1).getName());
        }

        String regex = "[";
        for (int i = 0; i <voices.size() ; i++) {
            regex += i+1;
        }
        regex += "]*";

        System.out.format("choose\n %s\n",message);
        String itemNo = "";
        do {
            itemNo = scanner.next();
        }while (!itemNo.matches(regex));

        return Integer.parseInt(itemNo);
    }
}