import math, sys, csv
n=0
for row in csv.reader(sys.stdin):
    t,h,a=map(float,row[:3]); level=row[3]
    tw=t*math.atan(0.151977*math.sqrt(h+8.313659))+math.atan(t+h)-math.atan(h-1.67633)+0.00391838*h**1.5*math.atan(0.023101*h)-4.686035
    expected=round(-0.2442+0.55399*tw+0.45535*t-0.0022*tw**2+0.00278*tw*t+3,1)
    status='OUTSIDE' if t>50 or h>99 else 'DANGER' if expected>=38 else 'WARNING' if expected>=35 else 'CAUTION' if expected>=33 else 'INTEREST' if expected>=31 else 'BELOW'
    assert (a,level)==(expected,status),(row,expected,status)
    n+=1
assert n==28896,n
print(f'{n:,} reference comparisons passed.')
