package com;

import com.enums.ItemChosen;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.function.Function;

public class Sender {
    private DataOutputStream dataOutputStream;


    private Function closeEveryThing;

    public Sender(DataOutputStream dataOutputStream,Function closeEveryThing) {
        this.dataOutputStream = dataOutputStream;
        this.closeEveryThing = closeEveryThing;
    }

    public void sendTextMessage(String message) {
        try {
            dataOutputStream.writeUTF(ItemChosen.TEXT_MESSAGE.toString());
            dataOutputStream.writeUTF(message);
            dataOutputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
            closeEveryThing.apply(null);
        }
    }

    public void sendImage(String userName,File image) {
        try {
            dataOutputStream.writeUTF(ItemChosen.IMAGE.toString());

            dataOutputStream.writeUTF(userName);
            dataOutputStream.writeUTF(image.getName());
            dataOutputStream.writeLong(image.length());
            dataOutputStream.flush();

            int n = 0;
            byte[] buf = new byte[4092];
            byte[] done = new byte[3];
            done = "done".getBytes(StandardCharsets.UTF_8);

            System.out.println("opened image:"+image.getName());
            //create new fileinputstream for each file
            FileInputStream fis = new FileInputStream(image);

            while ((n = fis.read(buf)) != -1) {
                dataOutputStream.write(buf, 0, n);
                dataOutputStream.flush();

            }
            dataOutputStream.write(done,0,3);
            dataOutputStream.flush();

        } catch (IOException e) {
            e.printStackTrace();
            closeEveryThing.apply(null);
        }
    }

    public void sendVoice(File voice,String userName) {
        try {
            dataOutputStream.writeUTF(ItemChosen.VOICE.toString());

            dataOutputStream.writeUTF(userName);
            dataOutputStream.writeUTF(voice.getName());
            dataOutputStream.writeLong(voice.length());
            dataOutputStream.flush();

            int n = 0;
            byte[] buffer = new byte[4092];
            byte[] done = new byte[3];
            done = "done".getBytes(StandardCharsets.UTF_8);

            System.out.println("sending voice:"+voice.getName()+" ...");
            FileInputStream fis = new FileInputStream(voice);

            while ((n = fis.read(buffer)) != -1) {
                dataOutputStream.write(buffer, 0, n);
                dataOutputStream.flush();
            }
            dataOutputStream.write(done,0,3);
            dataOutputStream.flush();

            System.out.println("voice sent");

        } catch (IOException e) {
            e.printStackTrace();
            closeEveryThing.apply(null);
        }
    }

}
