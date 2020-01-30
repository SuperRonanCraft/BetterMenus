package me.SuperRonanCraft.AdvancedCustomMenu.references.web;

import me.SuperRonanCraft.AdvancedCustomMenu.Main;

public class CustomMetrics {

    private int handlers = 0; //Times a handler has been called
    private Metrics metrics;

    public CustomMetrics(Main pl){
        this.metrics = new Metrics(pl);
        load();
    }

    private void load(){
        metrics.addCustomChart(new Metrics.SingleLineChart("handlers", () -> {
            int amt = handlers;
            handlers = 0;
            return amt;
        }));
    }

    public void addHandler() {
        handlers++;
    }
}
