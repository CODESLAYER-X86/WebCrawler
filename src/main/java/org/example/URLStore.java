package org.example;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class URLStore {
private final ConcurrentHashMap<String,Boolean> visitedUrl =new ConcurrentHashMap<>();
private final BlockingQueue<String> urlQueue=new LinkedBlockingQueue<>();
private final AtomicInteger countCrawl=new AtomicInteger(0);
private volatile int maxPage=Integer.MAX_VALUE;

public void settingMaxPage(int maxPage){
    if(maxPage <=0){
        throw new IllegalArgumentException("It can not be a negative number");
    }
    this.maxPage=maxPage;
}

public boolean limitReached(){
    return countCrawl.get()>=maxPage;
}
public String pollNextURL(){
    int countCurrent;
    do{
        countCurrent=countCrawl.get();
        if(countCurrent>=maxPage){
            return null;
        }
    }while(!countCrawl.compareAndSet(countCurrent, countCurrent+1));
String url=urlQueue.poll();
if(url==null){
    countCrawl.decrementAndGet();
}
return url;
}
public int numberCountedCrawledPages(){
    return countCrawl.get();
}
public int getSizeOfQueue(){
    return urlQueue.size();
}
public boolean urlAdd(String url){
    if(url==null || url.trim().isEmpty()){
        return false;
    }
    if(visitedUrl.putIfAbsent(url, true)==null){
        urlQueue.offer(url);
        return true;
    }
    return false;
}
public boolean checkIfQueueEmpty(){
    return urlQueue.isEmpty();
}
}
