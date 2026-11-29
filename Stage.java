//////////////////////////////////////////////////////////////////////
/*
Copyright 2026 Lou Rosas

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program. If not, see <http://www.gnu.org/licenses/>.
*/
package rosas.lou.runnables;

import java.lang.*;
import java.util.*;
import rosas.lou.runnables.*;
import java.io.IOException;

public abstract class Stage extends SystemComponent{
   protected List<Engine> engines;
   protected FuelSystem   fuelSystem;
   protected int          stage;
   protected double       lowerLimitWeight;
   protected double       upperLimitWeight;

   //////////////////////////Public Methods///////////////////////////

   ////////////////SystemComponent Methods Overrides//////////////////
   //
   //
   //
   public void addSubscriber(Subscriber subscriber){
      synchronized(this.obj){
         try{
            this.publisher.addSubscriber(subscriber);
         }
         catch(NullPointerException npe){
            this.setPublisher(new StagePublisher());
            this.publisher.addSubscriber(subscriber);
         }
      }
   }

   //
   //
   //
   public void initializeComponent(String file)throws IOException{
      System.out.println("Stage");
      if(this.initializable == null){
         this.setInitializable(new StageInitializable(this.stage));
      }
      synchronized(this.obj){
         this.initializable.initialize(file);
      }
   }

   //
   //
   //
   public void setInitializable(Initializable init){
      super.setInitializable(init);
      if(this.isSimulation){
         if(this.dataFeeder == null){
            int stg = this.stage;
            this.dataFeeder = new StageDataFeeder(stg);
         }
         this.dataFeeder.addInitializable(this.initializable);
      }
   }

   //
   //
   //
   public void setSimulation(boolean isSim){
      super.setSimulation(isSim);
      try{
         Iterator<Engine> it = this.engines.iterator();
         while(it.hasNext()){
            it.next().setSimulation(isSim);
         }
      }
      catch(NullPointerException npe){}
      try{
         this.fuelSystem.setSimulation(isSim);
      }
      catch(NullPointerException npe){}
      if(this.isSimulation && this.initializable != null){
         if(this.dataFeeder == null){
            int stg = this.stage;
            this.dataFeeder = new StageDataFeeder(stg);
         }
         this.dataFeeder.addInitializable(this.initializable);
         this.dataFeeder.setStateSubstate(this.stateSubstate);
      }
   }

   /////////////////////////Protected Methods/////////////////////////
   //
   //
   //
   protected void alertSubscribers(){
      try{
         StageData stageData = null;
         if(this.getStateSubstate() != null){
            //Once the State is set, the Monitor Thread is running
            stageData = (StageData)this.monitorable.monitor();
         }
         else{
            stageData = (StageData)this.initializable.initialized();
         }
         this.publisher.publish(stageData);
      }
      catch(NullPointerException npe){}
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      System.out.println("*****************************************");
      System.out.println("Stage:  Alert Subscribers");
      System.out.println("*****************************************");
   }

   //
   //
   //
   protected void checkErrors(){
      String error = null;
      System.out.println("-----------------------------------------");
      System.out.println("Stage:  Check Errors");
      this.setLimits();
      double ll = this.lowerLimitWeight;
      double ul = this.upperLimitWeight;
      error = this.checkWeight(ll,ul);
      if(error != null){
         //Preserve the other errors from the Engines and Fuel Sys.
         synchronized(this.obj){
            this.monitorable.addError(error, true);
            try{
               this.publisher.publish(new RuntimeException(error));
            }
            catch(NullPointerException npe){}
         }
      }
      System.out.println("-----------------------------------------");
   }
   
   //
   //
   //
   protected String checkWeight(double ll, double ul){
      String error = null;
      StageData sd = null;
      try{
         synchronized(this.obj){
            sd = (StageData)this.monitorable.monitor();
            double weight = sd.weight();
            if(weight < ll || weight > ul){
               String we = String.format("%.2f",weight);
               error = new String("Weight Error:  " + we);
            }
         }
      }
      catch(NullPointerException npe){}
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      return error;
   }

   //
   //
   //
   protected void initializeEngines(String file)throws IOException{}

   //
   //
   //
   protected void initializeFuelSystem(String file)throws IOException{
   }

   //
   //
   //
   protected List<EngineData> monitorEngines(){
      List<EngineData> data = new LinkedList<EngineData>();
      try{
         Iterator<Engine> it = this.engines.iterator();
         while(it.hasNext()){
            data.add((EngineData)(it.next().monitor()));
         }
      }
      catch(NullPointerException npe){}
      //Test Prints--remove
      System.out.println("-----------------------------------------");
      System.out.println("\tStage: monitorEngines: "+data);
      System.out.println("-----------------------------------------");
      return data;
   }

   //
   //
   //
   protected FuelSystemData monitorFuelSystem(){
      FuelSystemData data = null;
      try{
         data = (FuelSystemData)this.fuelSystem.monitor();
      }
      catch(NullPointerException npe){}
      //Test Prints Remove
      System.out.println("-----------------------------------------");
      System.out.println("\tStage:  Monitor Fuel System: "+data);
      System.out.println("-----------------------------------------");
      return data;
   }

   //
   //
   //
   protected void monitorStage(){
      System.out.println("-----------------------------------------");
      System.out.println("\tStage:  Monitor Stage");
      if(this.isSimulation){
         try{
            synchronized(this.obj){
               StageData d = (StageData)this.dataFeeder.monitor();
               this.monitorable.addData(d);
            }
         }
         catch(ClassCastException cce){
            cce.printStackTrace();
            System.exit(1);
         }
      }
      else{}
      System.out.println("-----------------------------------------");
   }

   //
   //
   //
   protected void setEngineData(){
      System.out.println("-----------------------------------------");
      System.out.println("\tStage:  setEngineData()");
      synchronized(this.obj){
         this.monitorable.addData("Engines", this.monitorEngines());
      }
      System.out.println("-----------------------------------------");
   }

   //
   //
   //
   protected void setFuelSystemData(){
      System.out.println("-----------------------------------------");
      System.out.println("\tStage:  setFuelSystemData()");
      synchronized(this.obj){
         FuelSystemData fsd = this.monitorFuelSystem();
         this.monitorable.addData("Fuel System",fsd);
      }
      System.out.println("-----------------------------------------");
   }

   //
   //
   //
   protected void setLimits(){
      StageData data = null;
      if(this.getStateSubstate() != null){
         if(this.getStateSubstate().state() == INIT){
            data = (StageData)this.initializable.initialized();
            double tol = data.tolerance();
            this.lowerLimitWeight = (tol)*data.dryWeight();
            this.upperLimitWeight = (2-tol)*data.dryWeight();
         }
      }
      else{
         this.lowerLimitWeight = Double.NaN;
         this.upperLimitWeight = Double.NaN;
      }
   }

   /////////////////SystemComponent Protected Methods/////////////////
   //
   //
   //
   protected void setMonitorable(){
      this.setMonitorable(new StageMonitorable());
   }


   /////////////////StateMutable Interface Overrides//////////////////
   //
   //
   //
   public void setStateSubstate(LaunchStateSubstate ss){
      super.setStateSubstate(ss);
      try{
         Iterator<Engine> it = this.engines.iterator();
         while(it.hasNext()){
            it.next().setStateSubstate(ss);
         }
      }
      catch(NullPointerException npe){
         npe.printStackTrace();
      }
      try{
         this.fuelSystem.setStateSubstate(ss);
      }
      catch(NullPointerException npe){
         npe.printStackTrace();
      }
   }
}
//////////////////////////////////////////////////////////////////////
