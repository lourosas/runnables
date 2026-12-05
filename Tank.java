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

import java.util.*;
import java.io.*;
import rosas.lou.runnables.*;

public abstract class Tank extends SystemComponent{
   protected int     stage;
   protected int     number;
   protected double  lowerLimitCapacity;
   protected double  upperLimitCapacity;
   protected double  lowerLimitER;
   protected double  upperLimitER;
   protected double  lowerLimitTemp;
   protected double  upperLimitTemp;

   /////////////////SystemComponent Methods Overrides/////////////////
   //
   //
   //
   public void addSubscriber(Subscriber subscriber){
      try{
         this.publisher.addSubscriber(subscriber);
      }
      catch(NullPointerException npe){
         this.setPublisher(new TankPublisher());
         this.publisher.addSubscriber(subscriber);
      }
   }

   //
   //
   //
   public void initializeComponent(String file)throws IOException{
      System.out.println("Initialize Tank");
      if(this.initializable == null){
         int stg = this.stage;
         int num = this.number;
         this.setInitializable(new TankInitializable(stg, num));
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
         if(this.dataFeeder == null){
            int stg = this.stage;
            int num = this.number;
            this.dataFeeder = new TankDataFeeder(stg,num);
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
            int stg = this.stage;
            int num = this.number;
            this.dataFeeder = new TankDataFeeder(stg,num);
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
      //Since this is a primitive type to the System, everything is
      //handled at the Tank (Abstract) Level...
      try{
         TankData tankData = null;
         if(this.getStateSubstate() != null){
            //Once the State is set, the Monitoarble Thread is running
            tankData = (TankData)this.monitorable.monitor();
         }
         else{
            tankData = (TankData)this.initializable.initialized();
         }
         //Notify the Subscribers
         this.publisher.publish(tankData);
      }
      catch(NullPointerException npe){}
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      System.out.println("-----------------------------------------");
      System.out.println("Tank:  Alert Subscribers");
      System.out.println("-----------------------------------------");
   }

   //
   //
   //
   protected String checkCapacity(double ll, double ul){
      String error = null;
      TankData td  = null;
      try{
         synchronized(this.obj){
            td = (TankData)this.monitorable.monitor();
            double capacity = td.capacity();
            if(capacity < ll || capacity > ul){
               String cpe = String.format("%.4f", capacity);
               error = new String("Capacity Error: " + cpe);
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
   protected String checkEmptyRate(double ll, double ul){
      String error = null;
      TankData td  = null;
      try{
         synchronized(this.obj){
            td = (TankData)this.monitorable.monitor();
            double emptyRate = td.emptyRate();
            if(emptyRate < ll || emptyRate > ul){
               String ers = String.format("%.4f", emptyRate);
               error = new String("Empty Rate Error: " + ers);
            }
         }
      }
      catch(NullPointerException npe){}
      catch(ClassCastException  cce){
         cce.printStackTrace();
         System.exit(1);
      }
      return error;
   }

   //
   //
   //
   protected void checkErrors(){
      //What all needs checking?
      //Capacity
      //Temp
      //Empty Rate...
      //the Derived values of Mass Loss Rate and current weight will
      //reflect the Stability of the System...
      System.out.println("-----------------------------------------");
      System.out.println("Tank:  Check Errors");
      this.setLimits();
      System.out.println("-----------------------------------------");
   }

   //
   //
   //
   protected void checkInitializedStateErrors(){
      double lowerLimit   = 0.;
      double upperLimit   = 0.001;
      String error        = null;
      String pubError     = null;
      System.out.println("-----------------------------------------");
      System.out.println("Tank: Check Initialized State Errors");
      error = this.checkCapacity(lowerLimit,upperLimit);
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      error = this.checkEmptyRate(lowerLimit,upperLimit);
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      lowerLimit = 273.15;
      upperLimit = 373.15;
      error = this.checkTemperature(lowerLimit,upperLimit);
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      if(pubError != null){
         this.monitorable.addError(pubError, false);
         try{
            this.publisher.publish(new RuntimeException(pubError));
         }
         catch(NullPointerException npe){}
      }
      System.out.println("-----------------------------------------");
   }

   //
   //
   //
   protected String checkTemperature(double ll, double ul){
      String error = null;
      TankData td  = null;
      try{
         synchronized(this.obj){
            td = (TankData)this.monitorable.monitor();
            double temp = td.temperature();
            if(temp < ll || temp > ul){
               String tme = String.format("%.2f",temp);
               error = new String("Temperature Error:  " + tme);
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
   protected void monitorTank(){
      if(this.isSimulation){
         System.out.println("--------------------------------------");
         System.out.println("Tank:  Monitor Tank");
         try{
            //The Monitor runs off its own Thread...so will have
            //the Monitor will have to grab its own lock to
            //ensure no race condition...
            TankData data = null;
            data = (TankData)this.dataFeeder.monitor();
            synchronized(this.obj){
               this.monitorable.addData(data);
            }
         }
         catch(ClassCastException cce){
            cce.printStackTrace();
            System.exit(1);
         }
         System.out.println("--------------------------------------");
      }
      else{}
   }

   //
   //
   //
   protected void setLimits(){
      TankData data = null;
      if(this.getStateSubstate() != null){
         if(this.getStateSubstate().state() == INIT){
            this.lowerLimitCapacity = 0.;
            this.upperLimitCapacity = 0.001;
            this.lowerLimitER = this.lowerLimitCapacity;
            this.upperLimitER = this.upperLimitCapacity;
            
         }
      }
   }

   /////////////////SystemComponents Protected Methods////////////////
   //
   //
   //
   protected void setMonitorable(){
      this.setMonitorable(new TankMonitorable());
   }
}
//////////////////////////////////////////////////////////////////////
