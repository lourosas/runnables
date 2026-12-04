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

public class RocketMonitorable implements Monitorable{
   private Object        _obj;
   private RocketData    _rocketData;

   {
      _obj        = null;
      _rocketData = null;
   };

   ////////////////////////////Constructors///////////////////////////
   //
   //
   //
   public RocketMonitorable(){
      this._obj = new Object();
   }

   //////////////////////////Private Methods//////////////////////////
   //
   //
   //
   private void appendError(Object error){
      try{
         String  mod         = this._rocketData.model();
         int     stg         = this._rocketData.currentStage();
         int     stgs        = this._rocketData.numberOfStages();
         double  ew          = this._rocketData.emptyWeight();
         double  lw          = this._rocketData.loadedWeight();
         double  cw          = this._rocketData.calculatedWeight();
         boolean isE         = this._rocketData.isError();
         String  err         = this._rocketData.error();
         if(isE){
           err = this._rocketData.error() + "\n" + (String)error;
         }
         else{
            err = (String)error;
            isE = true;
         }
         PayloadData pd      = this._rocketData.payloadData();
         List<StageData> lst = this._rocketData.stages();
         double tol          = this._rocketData.tolerance();
         RocketData rd       = new GenericRocketData(mod,stg,stgs,ew,
                                            lw,cw,isE,err,pd,lst,tol);
         this._rocketData = rd;
   
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
   }

   //
   //
   //
   private List<StageData> convertToStageDataList(Object data){
      List<StageData> sdl = null;
      try{
         if(data instanceof List<?> rawList){
            sdl = new LinkedList<StageData>();
            Iterator<?> it = rawList.iterator();
            while(it.hasNext()){
               Object obj = it.next();
               try{
                  sdl.add((StageData)obj);
               }
               catch(ClassCastException cce){
                  System.out.println(cce);
                  System.exit(1);
               }
            }
         }
      }
      catch(NullPointerException npe){}
      return sdl;
   }

   //
   //
   //
   private void setData(String type, Object data){
      String inputType = type.toUpperCase();
      if(inputType.contains("ERROR")){
         synchronized(this._obj){
            this.setError(data);
         }
      }
      else if(inputType.contains("STAGE")){
         this.setUpStageData(data);
      }
      else if(inputType.contains("CAPSULE")){}
   }

   //
   //
   //
   private void setData(String type, Object data, boolean toAppend){
      String inputType = type.toUpperCase();
      if(inputType.contains("ERROR")){
         if(toAppend){
            synchronized(this._obj){
               this.appendError(data);
            }
         }
         else{
            this.setError(data);
         }
      }
   }

   //
   //
   //
   private void setError(Object error){
      try{
         String  mod         = this._rocketData.model();
         int     stg         = this._rocketData.currentStage();
         int     stgs        = this._rocketData.numberOfStages();
         double  ew          = this._rocketData.emptyWeight();
         double  lw          = this._rocketData.loadedWeight();
         double  cw          = this._rocketData.calculatedWeight();
         boolean isE         = true;
         String  err         = (String)error;
         PayloadData pd      = this._rocketData.payloadData();
         List<StageData> lst = this._rocketData.stages();
         double  tol         = this._rocketData.tolerance();
         RocketData rd       = new GenericRocketData(mod,stg,stgs,ew,
                                            lw,cw,isE,err,pd,lst,tol);
         synchronized(this._obj){
            this._rocketData = rd;
         }
      }
      catch(ClassCastException cce){}
   }

   //
   //
   //
   private void setUpStageData(Object data){
      List<StageData> sdl = this.convertToStageDataList(data);
      try{
         String      mod  = this._rocketData.model();
         int         stg  = this._rocketData.currentStage();
         int        stgs  = this._rocketData.numberOfStages();
         double       ew  = this._rocketData.emptyWeight();
         double       lw  = this._rocketData.loadedWeight();
         double       cw  = this._rocketData.calculatedWeight();
         boolean     isE  = this._rocketData.isError();
         String      err  = this._rocketData.error();
         PayloadData  pd  = this._rocketData.payloadData();
         double      tol  = this._rocketData.tolerance();
         if(sdl == null){
            if(data == null){
               //Set the List to null
               sdl = null;
            }
            else{
               StageData sd = null;
               try{
                  sd = (StageData)data;
               }
               catch(ClassCastException cce){
                  cce.printStackTrace();
                  System.exit(1);
               }
               try{
                  sdl.add(sd);
               }
               catch(NullPointerException npe){
                  sdl = new LinkedList<StageData>();
                  sdl.add(sd);
               }
            }
         }
         RocketData rd = new GenericRocketData(mod,stg,stgs,ew,lw,cw,
                                               isE,err,pd, sdl,tol);
         synchronized(this._obj){
            this._rocketData = rd;
         }
      }
      catch(NullPointerException npe){}
   }

   ////////////////Monitorable Interface Implementation///////////////
   //
   //
   //
   public void addData(Object data){
      try{
         synchronized(this._obj){
            this._rocketData = (RocketData)data;
         }
      }
      catch(ClassCastException cce){
         //This print out is probably going to stay
         cce.printStackTrace();
         System.exit(1);
      }
   }

   //
   //
   //
   public void addData(String type, Object data){
      this.setData(type, data);
   }

   //
   //
   //
   public void addError(String error, boolean toAppend){
      if(toAppend){
         this.setData("Error", error, toAppend);
      }
      else{
         this.setData("Error", error);
      }
   }

   //
   //
   //
   public Object monitor(){
      synchronized(this._obj){
         return this._rocketData;
      }
   }
}
//////////////////////////////////////////////////////////////////////
