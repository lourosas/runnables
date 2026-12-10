//////////////////////////////////////////////////////////////////////
/*
Copyright 2024 Lou Rosas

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

public abstract class Engine extends SystemComponent{
   protected int    engine;            //Engine Number
   protected int    stage;             //Stage
   protected double lowerLimitER;      //Lower Limit Exhaust Flow Rate
   protected double upperLimitER;
   protected double lowerLimitFFR;
   protected double upperLimitFFR;
   protected double lowerLimitTemp;
   protected double upperLimitTemp;
   //protected double exhaustFlowRate;
   //protected double fuelFlowRate;
   //protected double temperature;

   /////////////////SystemComponent Methods Overrides/////////////////
   //
   //
   //
   public void addSubscriber(Subscriber subscriber){
      try{
         this.publisher.addSubscriber(subscriber);
      }
      catch(NullPointerException npe){
         this.setPublisher(new EnginePublisher());
         this.publisher.addSubscriber(subscriber);
      }
   }

   //
   //
   //
   public void initializeComponent(String file)throws IOException{
      System.out.println("Initialize Engine");
      if(this.initializable == null){
         int en = this.engine;
         int st = this.stage;
         //Stage and Engine Number is needed
         this.setInitializable(new EngineInitializable(en, st));
      }
      synchronized(this.obj){
         this.initializable.initialize(file);
      }
      this.setMonitorable();
      this.alertSubscribers();
   }

   //
   //
   //
   public void setInitializable(Initializable init){
      super.setInitializable(init);
      if(this.isSimulation){
         //Grab or create the Data Feeder
         //Add the Initializable to the Data Feeder
         if(this.dataFeeder == null){
            int eng = this.engine;
            int stg = this.stage;
            this.dataFeeder = new EngineDataFeeder(eng,stg);
         }
         this.dataFeeder.addInitializable(this.initializable);
      }
   }

   //
   //
   //
   public void setSimulation(boolean isSim){
      super.setSimulation(isSim);
      if(this.isSimulation && this.initializable != null){
         //Grab or create the Data Feeder
         //Add Initializable to the Data Feeder
         //Set the substate to the Feeder
         if(this.dataFeeder == null){
            int eng = this.engine;
            int stg = this.stage;
            this.dataFeeder = new EngineDataFeeder(eng,stg);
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
      //Everything can be handled at the Engine (Abstract) Level
      //In Initializaton, any way...
      try{
         EngineData engineData = null;
         if(this.getStateSubstate() != null){
            //Once the State is set, the Monitor Thread is running
            engineData = (EngineData)this.monitorable.monitor();
         }
         else{
            engineData = (EngineData)this.initializable.initialized();
         }
         //Notify the Subscribers
         this.publisher.publish(engineData);
      }
      catch(NullPointerException npe){}
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }   
      System.out.println("*****************************************");
      System.out.println("Engine:  Alert Subscribers");
      System.out.println("*****************************************");
   }


   //
   //
   //
   protected void checkErrors(){
      String error      = null;
      String pubError   = null;
      System.out.println("**************************************");
      System.out.println("Engine:  Check Errors");
      //Check the Exhaust Flow Rate
      //Check the Fuel Flow Rate
      //Check the Temperature
      //LOCK TO ENSURE NO RACE CONDITIONS!!!
      this.setLimits();
      error = this.checkExhaustFlowRate();
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      error = this.checkFuelFlowRate();
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      error = this.checkTemperature();
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      if(pubError != null){
         try{
            synchronized(this.obj){
               this.monitorable.addError(pubError, false);
               this.publisher.publish(new RuntimeException(pubError));
            }
         }
         catch(NullPointerException npe){}
      }
      System.out.println("**************************************");
   }

   //
   //
   //
   protected String checkExhaustFlowRate(){
      double ll = this.lowerLimitER;
      double ul = this.upperLimitER;
      return this.checkExhaustFlowRate(ll,ul);
   }

   //Input:  Lower Limit, Upper Limit
   //
   //
   protected String checkExhaustFlowRate(double ll, double ul){
      String error  = null;
      EngineData ed = null;
      try{
         synchronized(this.obj){
            ed = (EngineData)this.monitorable.monitor();
            double efr = ed.exhaustFlowRate();
            if(efr < ll || efr > ul){
               String err = String.format("%.4f",efr);
               error = new String("Exhaust Flow Rate Error:  "+ err);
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
   protected String checkFuelFlowRate(){
      System.out.println("Lower Limit: "+this.lowerLimitER);
      System.out.println("Upper Limit: "+this.upperLimitER);
      System.out.println("Lower Limit: "+this.lowerLimitFFR);
      System.out.println("Upper Limit: "+this.upperLimitFFR);
      double ll = this.lowerLimitFFR;
      double ul = this.upperLimitFFR;
      return this.checkFuelFlowRate(ll, ul);
   }

   //
   //
   //
   protected String checkFuelFlowRate(double ll, double ul){
      String error  = null;
      EngineData ed = null;
      try{
         synchronized(this.obj){
            ed = (EngineData)this.monitorable.monitor();
            double ffr = ed.fuelFlowRate();
            if(ffr < ll || ffr > ul){
               String err = String.format("%.4f", ffr);
               error = new String("Fuel Flow Rate Error: "+err);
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
   /*
   protected void checkInitializedStateErrors(){
      double lowerLimit = 0.;
      double upperLimit =0.001;
      String error      = null;
      String pubError   = null;
      System.out.println("***************************************");
      System.out.println("Engine: Check Initialized State Errors");
      error = this.checkExhaustFlowRate(lowerLimit,upperLimit);
      if(error != null){
         pubError = pubError != null ? pubError+"\n"+error : error;
      }
      error = this.checkFuelFlowRate(lowerLimit, upperLimit);
      if(error != null){
         pubError = pubError != null ? pubError+"\n"+error : error;
      }
      lowerLimit = 273.15;
      upperLimit = 373.15;
      error = this.checkTemperature(lowerLimit, upperLimit);
      if(error != null){
         pubError = pubError != null ? pubError+"\n"+error : error;
      }
      if(pubError != null){
         this.monitorable.addError(error,false);
         try{
            this.publisher.publish(new RuntimeException(pubError));
         }
         catch(NullPointerException npe){}
      }
      System.out.println("***************************************");
   }
   */

   //
   //
   //
   protected String checkTemperature(){
      double ll = this.lowerLimitTemp;
      double ul = this.upperLimitTemp;
      return this.checkTemperature(ll, ul);
   }
   
   //
   //
   //
   protected String checkTemperature(double ll, double ul){
      String error  = null;
      EngineData ed = null;
      try{
         synchronized(this.obj){
            ed = (EngineData)this.monitorable.monitor();
            double temperature = ed.temperature();
            if(temperature < ll || temperature > ul){
               String tem = String.format("%.2f", temperature);
               error = new String("Temperature Error: "+tem);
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
   protected void monitorEngine(){
      if(this.isSimulation){
         System.out.println("++++++++++++++++++++++++++++++++++++++");
         System.out.println("        Engine:  Monitor Engine");
         synchronized(this.obj){
            try{
               EngineData data = null;
               data = (EngineData)this.dataFeeder.monitor();
               this.monitorable.addData(data);
            }
            catch(ClassCastException cce){
               cce.printStackTrace();
               System.exit(1);
            }
         }
         System.out.println("++++++++++++++++++++++++++++++++++++++");
      }
      else{}
   }
   
   //
   //
   //
   protected void setLimits(){
      if(this.getStateSubstate() != null){
         if(this.getStateSubstate().state() == INIT){
            this.lowerLimitER     = 0.;
            this.upperLimitER     = 0.001;
            this.lowerLimitFFR    = this.lowerLimitER;
            this.upperLimitFFR    = this.upperLimitER;
            this.lowerLimitTemp   = 273.15;//0   Deg C
            this.upperLimitTemp   = 373.15;//100 Deg C
         }
      }

   }

   /////////////////SystemComponents Protected Methods////////////////
   //
   //
   //
   protected void setMonitorable(){
      this.setMonitorable(new EngineMonitorable());
   }
}
//////////////////////////////////////////////////////////////////////
