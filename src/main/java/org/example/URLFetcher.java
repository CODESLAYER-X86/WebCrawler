package org.example;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class URLFetcher {
    public Set<String> fetchLinks(String url) throws IOException{
        Set<String> links=new HashSet<>();
        try{
            Document document= Jsoup.connect(url).timeout(5000).get();
            System.out.println("Download: "+url);
            System.out.println("Title: "+document.title());

            Elements anchorTags=document.select("a[href]");
            for(Element link:anchorTags){
                String extractedUrl=link.absUrl("href");
                if(extractedUrl!=null && !extractedUrl.contains("#") && extractedUrl.startsWith("http")){
                    links.add(extractedUrl);
                }
            }
            System.out.println("Found" + links.size() + "links on" + url);
        }catch (IOException e){
            System.err.println("Sorry, URL could not be fatched" + url +"-"+e.getMessage());
            throw e;
        }
    return links;
    }
}
