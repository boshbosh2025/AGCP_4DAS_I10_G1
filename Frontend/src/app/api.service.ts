import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
export interface Statistics { totalGroups:number; totalMembers:number; validatedGroups:number; averageQualityScore:number|null; }
export interface GroupMember {studentId:string; role:string}
export interface AgcpGroup {id:string; projectId:string; name:string; status:string; qualityScore:number|null; members:GroupMember[]}
export interface AgcpProject {id:string;title:string;description:string;teacherId:string;deadline:string;createdAt?:string}
@Injectable({providedIn:'root'}) export class ApiService {
 private http=inject(HttpClient); private base='/api-backend';
 statistics(){return this.http.get<Statistics>(this.base+'/analytics/api/analytics/statistics');}
 groups(){return this.http.get<AgcpGroup[]>(this.base+'/group/api/groups');}
 projects(){return this.http.get<AgcpProject[]>(this.base+'/group/api/projects');}
 createProject(body:Omit<AgcpProject,'id'|'createdAt'>){return this.http.post<AgcpProject>(this.base+'/group/api/projects',body);}
 createGroup(body:{projectId:string;name:string;members:GroupMember[]}){return this.http.post<AgcpGroup>(this.base+'/group/api/groups',body);}
 validateGroup(id:string){return this.http.put<AgcpGroup>(this.base+'/group/api/groups/'+encodeURIComponent(id)+'/validate',{});}
}