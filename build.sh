for master_file in `echo .\/src\/main\/webapp\/WEB-INF\/app\/merchant.html .\/src\/main\/webapp\/WEB-INF\/app\/fpopr.html .\/src\/main\/webapp\/WEB-INF\/app\/merchadmin.html .\/src\/main\/webapp\/WEB-INF\/app\/login.html`
do
#{
        echo "Processing for file:" ${master_file}
        grep "?v=" ${master_file} | while read line
        do
        #{
                file_name=`echo $line | cut -d "?" -f1 | awk 'BEGIN{FS="/"}{print $NF}'`
                #echo "start find"
                file_with_path=`find . -name ${file_name} | grep src`
                #echo "end find"
                new_version=`git log -n 1 ${file_with_path} | grep commit | cut -d " " -f2 | cut -c 1-7`
                new_version=`echo ${new_version:0:7}`
                sed -i "s/${file_name}?v\=0\.0\.0/${file_name}?v\=${new_version}/g" ${master_file}
        #}
        done
#}
done
prop_file=`pwd|rev|cut -d "/" -f3|rev`
#echo ${prop_file}
new_version1=`git log -n 1 ${file_with_path} | grep commit | cut -d " " -f2 | cut -c 1-7`
new_version1=`echo ${new_version1:0:7}`
sed -i "s/version\=.*$/version\=${new_version1}/g" .\/src\/main\/resources\/${prop_file}\/portal.properties


mvn clean install -P ${prop_file} -Dmaven.test.skip=true