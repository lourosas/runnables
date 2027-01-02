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
import java.io.*;
import rosas.lou.runnables.*;
import rosas.lou.clock.*;

public abstract class LaunchMechanism extends SystemComponent{
   protected int         holdNumber;
   protected Rocket      rocket;
   protected double      lowerLimitWeight;
   protected double      upperLimitWeight;
   protected double      lowerLimitTension;
   protected double      upperLimitTension;
   protected double      lowerLimitAngle;
   protected double      upperLimitAngle;

   ///////////////////////////Public Methods//////////////////////////
   //
   //
   //
   public void addRocket(Rocket rckt){
      if(rckt != null){
         this.rocket = rckt;
         int hn = this.holdNumber;
         Rocket rkt = this.rocket;
         this.dataFeeder = new LaunchMechanismDataFeeder(hn,rkt);
         this.dataFeeder.addInitializable(this.initializable);
         this.dataFeeder.setStateSubstate(this.stateSubstate);
      }
   }

   /////////////////////////Protected Methods/////////////////////////
   ///
   ///
   ///
   protected void alertSubscribers(){
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      System.out.println("Launch Mechanism:  alertSubscribers()");
      try{
         LaunchMechanismData lmd = null;
         //Once the State is set, the Monitorable Thread is running
         if(this.getStateSubstate() != null){
            synchronized(this.obj){
               lmd = (LaunchMechanismData)this.monitorable.monitor();
            }
         }
         else{
            lmd = (LaunchMechanismData)this.initializationStatus();
         }
         //Notify the Subscribers
         this.publisher.publish(lmd);
      }
      catch(NullPointerException npe){}
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
   }

   //
   //
   //
   protected void checkErrors(){
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      System.out.println("Launch Mechanism:  checkErrors()");
      //Check Weight
      //Check Tension on the Arm
      //Check Hold Angle
      double ll       = Double.NaN;
      double ul       = Double.NaN;
      String error    = null;
      String pubError = null;
      //this.setLimits();
      ll = this.lowerLimitWeight;
      ul = this.upperLimitWeight;
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      System.out.println(ll);
      System.out.println(ul);
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      error = this.checkWeight(ll, ul);
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      ll = this.lowerLimitTension;
      ul = this.upperLimitTension;
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      System.out.println(ll);
      System.out.println(ul);
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      error = this.checkTension(ll, ul);
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      ll = this.lowerLimitAngle;
      ul = this.upperLimitAngle;
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      System.out.println(ll);
      System.out.println(ul);
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      error = this.checkHoldAngle(ll, ul);
      if(error != null){
         pubError = (pubError != null) ? pubError+"\n"+error : error;
      }
      if(pubError != null){
         try{
            synchronized(this.obj){
               this.monitorable.addError(pubError,false);
               this.publisher.publish(new RuntimeException(pubError));
            }
         }
         catch(NullPointerException npe){}
      }
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
   }

   //
   //
   //
   private String checkHoldAngle(double ll, double ul){
      return null;
   }

   //
   //
   //
   protected String checkTension(double ll, double ul){
      return null;
   }

   //
   //
   //
   protected String checkWeight(double ll, double ul){
      return null;
   }

   //
   //
   //
   protected void monitorMechanism(){
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
      System.out.println("Launch Mechanism:  monitorMechansim()");
      if(this.isSimulation){
         //Test Prints to go here
         try{
            //The Monitor Runs off its own Thread...so the Monitor
            //will grab its own lock to ensure no race condition
            LaunchMechanismData data = null;
            data = (LaunchMechanismData)this.dataFeeder.monitor();
            synchronized(this.obj){
               this.monitorable.addData(data);
            }
         }
         catch(ClassCastException cce){
            cce.printStackTrace();
            System.exit(1);
         }
      }
      else{}
      System.out.println("+++++++++++++++++++++++++++++++++++++++++");
   }

   //
   //
   //
   protected void setLimits(){
      double angle              = Double.NaN; //more to add
      double tol                = Double.NaN;
      double weight             = Double.NaN;
      double tension            = Double.NaN;
      LaunchMechanismData data  = null;
      RocketData rdata          = null;
      try{
         //Will NEED TO COMPARE against the Initialized data
         synchronized(this.obj){
            data  = (LaunchMechanismData)this.initializationStatus();
            if(this.rocket != null){
               rdata = (RocketData)this.rocket.initializationStatus();
            }
         }
         angle = data.angle();
         tol   = data.tolerance();
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      this.lowerLimitAngle = angle*tol;
      this.upperLimitAngle = (2-tol)*angle;
      if(this.getStateSubstate() != null){
         if(this.getStateSubstate().state() == INIT){
            if(rdata == null){
               weight = 0.;
            }
            else{
               weight  = rdata.emptyWeight();
            }
         }
         tension = weight/Math.sin(Math.toRadians(angle));
         this.lowerLimitWeight  = weight*tol;
         this.upperLimitWeight  = (weight==0)?0.001:(2-tol)*weight;
         this.lowerLimitTension = tol*tension;
         this.lowerLimitTension = (tension==0)?0.001:(2-tol)*tension;
      }
   }

   //////////////////SystemComponent Methods Overrides////////////////
   //
   //
   //
   public void addSubcriber(Subscriber subscriber){
      synchronized(this.obj){
         try{
            this.publisher.addSubscriber(subscriber);
         }
         catch(NullPointerException npe){
            this.setPublisher(new LaunchMechanismPublisher());
            this.publisher.addSubscriber(subscriber);
         }
      }
   }

   //
   //
   //
   public void initializeComponent(String file)throws IOException{
      try{
         synchronized(this.obj){
            this.initializable.initialize(file);
         }
      }
      catch(NullPointerException npe){
         LaunchMechanismInitializable lmi = null;
         lmi = new LaunchMechanismInitializable(this.holdNumber);
         this.setInitializable(lmi);
         synchronized(this.obj){
            this.initializable.initialize(file);
         }
      }
      LaunchMechanismData lmd = null;
      lmd = (LaunchMechanismData)this.initializable.initialized();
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
            int hn = this.holdNumber;
            Rocket rckt = this.rocket;
            this.dataFeeder = new LaunchMechanismDataFeeder(hn,rckt);
         }
         this.dataFeeder.addInitializable(this.initializable);
         this.dataFeeder.setStateSubstate(this.stateSubstate);
      }
      else{
         this.dataFeeder = null;
      }
   }

   //
   //
   //
   public void setSimulation(boolean isSim){
      super.setSimulation(isSim);
      if(this.isSimulation && this.initializable != null){
         //Grab or create the Data Feeder
         //Add initializable to the Data Feedeer
         //Set the State Substate to the Data Feeder
         if(this.dataFeeder == null){
            int hn = this.holdNumber;
            Rocket rckt = this.rocket;
            this.dataFeeder = new LaunchMechanismDataFeeder(hn,rckt);
         }
         this.dataFeeder.addInitializable(this.initializable);
         this.dataFeeder.setStateSubstate(this.stateSubstate);
      }
      else{
         this.dataFeeder = null;
      }
   }

   ///////////SystemComponent Methods Protected Overrides/////////////
   ///
   ///
   ///
   protected void setMonitorable(){
      this.setMonitorable(new LaunchMechanismMonitorable());
   }

   //////////////////StateMutable Interface Overrides/////////////////
   ///
   ///
   ///
   public void setStateSubstate(LaunchStateSubstate ss){
      super.setStateSubstate(ss);
      try{
         this.dataFeeder.setStateSubstate(ss);
      }
      catch(NullPointerException npe){}
      this.setLimits();
   }
}
//////////////////////////////////////////////////////////////////////
