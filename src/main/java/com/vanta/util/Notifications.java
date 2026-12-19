package com.vanta.util;
import java.util.ArrayDeque;
import java.util.Deque;
public class Notifications {
    public static class Note { public String title, body; public long at = System.currentTimeMillis();
        Note(String t,String b){title=t;body=b;} }
    public final Deque<Note> notes = new ArrayDeque<Note>();
    public final Deque<Note> history = new ArrayDeque<Note>();
    public void push(String t, String b){
        Note n=new Note(t,b); notes.addLast(n); history.addFirst(n);
        while(history.size()>30) history.removeLast();
        if(notes.size()>4) notes.removeFirst();
    }
    public void tickPrune(){
        long now=System.currentTimeMillis();
        while(!notes.isEmpty() && now-notes.peekFirst().at>5000) notes.removeFirst();
    }
}
