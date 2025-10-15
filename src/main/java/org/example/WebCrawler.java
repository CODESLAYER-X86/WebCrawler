package org.example;

import java.util.Scanner;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class WebCrawler {
    private final ExecutorService executorService;
    private final CompletionService<Integer> integerCompletionService;
    private final AtomicInteger submittedTask;
    private final URLStore urlStore;
    private final URLFetcher urlFetcher;
    private final int maxDepth;

    public WebCrawler(int maxThread, int maxPage, int maxDepth) {
        this.executorService = Executors.newFixedThreadPool(maxThread);
        this.integerCompletionService = new ExecutorCompletionService<>(executorService);
        this.submittedTask = new AtomicInteger(0);
        this.urlStore = new URLStore();
        this.urlFetcher = new URLFetcher();
        this.maxDepth = maxDepth;
        urlStore.settingMaxPage((maxPage));
    }

    public void crawl(String startURL) throws InterruptedException{
        urlStore.urlAdd(startURL);
        submitTask(0);

        int totalLinks=0;
        int completed=0;
        int submitted=submittedTask.get();

        while (completed<submitted){
            Future<Integer> future= integerCompletionService.poll(1, TimeUnit.SECONDS);
            if (future!=null){
                try {
                    int links=future.get();
                    totalLinks+=links;
                }catch (ExecutionException e){
                    System.err.println("Failed "+e.getCause().getMessage());
                    e.getCause().printStackTrace(System.err);
                }
                completed++;
            }
            submitted=submittedTask.get();
        }

        executorService.shutdown();;
        if (!executorService.awaitTermination(5,TimeUnit.MINUTES)){
            executorService.shutdownNow();
        }
        System.out.println("Task Completed");
        System.out.println("Total page found: "+urlStore.numberCountedCrawledPages());
        System.out.println("The number of link found :"+totalLinks);
        System.out.println("Total Task done: "+submittedTask.get());

        if (urlStore.getSizeOfQueue()>0){
            System.out.println("Note: "+urlStore.getSizeOfQueue());
        }
    }



    public void submitTask(int currentDepth) {
        try {
            integerCompletionService.submit(new CrawlerTask(urlStore, urlFetcher, maxDepth, currentDepth, this));
            submittedTask.incrementAndGet();
        } catch (RejectedExecutionException e) {
            System.out.println("Failed to submit task at depth" + currentDepth + ":" + e.getMessage());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Scanner sc=new Scanner(System.in);
        System.out.println("Enter Your url :");
        String url=sc.nextLine();
        System.out.println("Enter the page you want to crawl");
        int maxPage=sc.nextInt();

        System.out.println("Enter the number of max thread that can be used");
        int maxThread=sc.nextInt();

        sc.close();
        long start= System.currentTimeMillis();

        WebCrawler crawler=new WebCrawler(maxThread,maxPage,100);
        crawler.crawl(url);

        long timeTaken=System.currentTimeMillis() - start;
        System.out.println("Time Taken: "+(timeTaken/1000.0)+"second");
    }
}
