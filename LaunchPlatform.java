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
public abstract class LaunchPlatform extends SystemComponent{
   protected List<LaunchMechanism> mechanisms;
   protected Rocket                rocket;
   ///////////////////////////Public Methods//////////////////////////
   //
   //
   //
   public void addRocket(Rocket rckt){
      if(rckt != null){
         this.rocket = rckt;
         this.dataFeeder = new LaunchPlatformDataFeeder(this.rocket);
         this.dataFeeder.addInitializable(this.initializable);
         this.dataFeeder.setStateSubstate(this.stateSubstate);
         try{
            Iterator<LaunchMechanism> it = null;
            it = this.mechanisms.iterator();
            while(it.hasNext()){
               it.next().addRocket(rckt);
            }
         }
         catch(NullPointerException npe){}
      }
   }

   /////////////////////////Protected Methods/////////////////////////
   ///
   ///
   ///
   protected void alertSubscribers(){
      System.out.println("*****************************************");
      System.out.println("Launch Platform:  alertSubscribers()");
      try{
         LaunchPlatformData lpd = null;
         //Once the State is set, the Monitorable Thread is running
         if(this.getStateSubstate() != null){
            synchronized(this.obj){
               lpd = (LaunchPlatformData)this.monitorable.monitor();
            }
         }
         else{
            lpd = (LaunchPlatformData)this.initializationStatus();
         }
         //Notify the Subscribers
         this.publisher.publish(lpd);
      }
      catch(NullPointerException npe){}
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      System.out.println("*****************************************");
   }

   //Nothing to do here...already done in the Launch Mechanism Data
   //
   //
   protected void checkErrors(){}

   //
   //
   //
   protected void initializeMechanisms(String file)
   throws IOException{
      LaunchPlatformData lpd = null;
      try{
         lpd = (LaunchPlatformData)this.initializationStatus();
         for(int i = 0; i < lpd.holds(); ++i){
            LaunchMechanism lm = new GenericLaunchMechanism(i+1);
            lm.initializeComponent(file);
            if(this.rocket != null){
               lm.addRocket(this.rocket);
            }
            LaunchMechanismData data = null;
            data = (LaunchMechanismData)lm.initializationStatus();
            synchronized(this.obj){
               this.initializable.initializeData("mechanism",data);
            }
            try{
               synchronized(this.obj){
                  this.mechanisms.add(lm);
               }
            }
            catch(NullPointerException npe){
               synchronized(this.obj){
                  this.mechanisms = new LinkedList<LaunchMechanism>();
                  this.mechanisms.add(lm);
               }
            }
         }
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
   }

   //
   //
   //
   protected double measureRocketWeight(List<LaunchMechanismData> li){
      double measuredWeight = 0.;
      //This needs to be revisited!!!
      System.out.println("*****************************************");
      System.out.println("Launch Platform:  measureRocketWeight()");
      try{
         if(this.rocket == null){
            throw new NullPointerException("No Rocket On Platform");
         }
         Iterator<LaunchMechanismData> it = li.iterator();
         while(it.hasNext()){
            measuredWeight += it.next().measuredWeight();
         }
      }
      catch(NullPointerException npe){
         //May or may not keep
         npe.printStackTrace();
         measuredWeight = 0;
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      System.out.println("Measured Weight:  "+measuredWeight);
      System.out.println("*****************************************");
      return measuredWeight;
   }

   //
   //
   //
   protected List<LaunchMechanismData> monitorHolds(){
      List<LaunchMechanismData> data = null;
      System.out.println("*****************************************");
      System.out.println("LaunchPlatform:  Monitor Holds");
      try{
         data = new LinkedList<LaunchMechanismData>();
         Iterator<LaunchMechanism> it = this.mechanisms.iterator();
         while(it.hasNext()){
            LaunchMechanismData current = null;
            current = (LaunchMechanismData)it.next().monitor();
            data.add(current);
         }
      }
      catch(NullPointerException npe){
         npe.printStackTrace();
         data = null;
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      System.out.println("*****************************************");
      return data;
   }

   //
   //
   //
   protected void monitorPlatform(){
      System.out.println("*****************************************");
      System.out.println("Launch Platform:  monitorPlatform()");
      if(this.isSimulation){
         try{
            //Basically, just get the initialized data into the
            //Monitorable
            LaunchPlatformData data = null;
            data = (LaunchPlatformData)this.dataFeeder.monitor();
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
      this.setPlatformData();
      System.out.println("*****************************************");
   }

   //
   //
   //
   protected void setPlatformData(){
      //double weight = this.measureRocketWeight();
      List<LaunchMechanismData> data = this.monitorHolds();
      double weight = this.measureRocketWeight(data);
      synchronized(this.obj){
         Double theWeight = Double.valueOf(weight);
         this.monitorable.addData("Total Weight",theWeight);
         this.monitorable.addData("Launch Mechanism", data);
      }
   }


   //////////////SystemComponent Methods Public Overrides/////////////
   //
   //
   //
   public void addSubscriber(Subscriber subscriber){
      synchronized(this.obj){
         try{
            this.publisher.addSubscriber(subscriber);
         }
         catch(NullPointerException npe){
            this.setPublisher(new LaunchPlatformPublisher());
            this.publisher.addSubscriber(subscriber);
         }
      }
   }

   //
   //
   //
   public void initializeComponent(String file)throws IOException{
      System.out.println("LaunchPlatform Initialize: "+file);
      try{
         synchronized(this.obj){
            this.initializable.initialize(file);
         }
      }
      catch(NullPointerException npe){
         this.setInitializable(new LaunchPlatformInitializable());
         synchronized(this.obj){
            this.initializable.initialize(file);
         }
      }
      this.initializeMechanisms(file);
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
            Rocket rckt = this.rocket;
            this.dataFeeder = new LaunchPlatformDataFeeder(rckt);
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
      //Stack Trace Prints are Temporary!!
      try{
         Iterator<LaunchMechanism> it = this.mechanisms.iterator();
         while(it.hasNext()){
            it.next().setSimulation(isSim);
         }
      }
      catch(NullPointerException npe){ npe.printStackTrace(); }
      if(this.isSimulation && this.initializable != null){
         if(this.dataFeeder == null){
            Rocket rckt = this.rocket;
            this.dataFeeder = new LaunchPlatformDataFeeder(rckt);
         }
         this.dataFeeder.addInitializable(this.initializable);
         this.dataFeeder.setStateSubstate(this.stateSubstate);
      }
      else{
         this.dataFeeder = null;
      }
   }

   /////////////SystemComponent Methods Protected Overrides///////////
   ///
   ///
   ///
   protected void setMonitorable(){
      this.setMonitorable(new LaunchPlatformMonitorable());
   }

   //////////////////StateMutable Interface Overrides/////////////////
   //
   //
   //
   public void setStateSubstate(LaunchStateSubstate ss){
      super.setStateSubstate(ss);
      try{
         Iterator<LaunchMechanism> it = this.mechanisms.iterator();
         while(it.hasNext()){
            it.next().setStateSubstate(ss);
         }
      }
      catch(NullPointerException npe){}
      //Do not need to worry about the Rocket--already set
      //Rocket is an association not a Composite...
   }
}
//////////////////////////////////////////////////////////////////////
