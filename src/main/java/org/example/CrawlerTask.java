package org.example;

import java.util.Set;
import java.util.concurrent.Callable;

public class CrawlerTask implements Callable<Integer> {
    private final URLStore urlStore;
    private final URLFetcher urlFetcher;
    private final int maxDepth;
    private final int currentDepth;
    private final WebCrawler webCrawler;


    public CrawlerTask(URLStore urlStore, URLFetcher urlFetcher, int maxDepth, int currentDepth, WebCrawler webCrawler) {
        this.urlStore = urlStore;
        this.urlFetcher = urlFetcher;
        this.maxDepth = maxDepth;
        this.currentDepth = currentDepth;
        this.webCrawler = webCrawler;
    }

    @Override
    public Integer call() throws Exception {
        if(currentDepth>maxDepth){
            return 0;
        }

        String url=urlStore.pollNextURL();
        if(url==null){
            return 0;
        }
        System.out.println(Thread.currentThread().getName()+ "crawling "+url+"(depth"+currentDepth+")");

        Set<String> links =urlFetcher.fetchLinks(url);
        if (links ==null || links.isEmpty()){
            return 0;
        }
        int linkCount=0;
        for(String link:links){
            if (urlStore.limitReached()){
                break;
            }
            if (urlStore.urlAdd(link)){
                webCrawler.submitTask(currentDepth+1);
                linkCount++;
            }
        }
        return linkCount;
    }
}
